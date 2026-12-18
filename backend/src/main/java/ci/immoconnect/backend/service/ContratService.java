package ci.immoconnect.backend.service;

import ci.immoconnect.backend.entite.*;
import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.backend.pdf.PdfSimple;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.*;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@ApplicationScoped
@Transactional
public class ContratService {
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    @PersistenceContext EntityManager em;
    @Inject JournalService journal;
    @Inject NotificationService notifications;

    boolean cautionPayee(Contrat c) {
        if (c.getCautionFcfa() == null || c.getCautionFcfa().signum() == 0) return true;
        return em.createQuery("select count(p) from Paiement p where p.contrat.id = :c and p.type = :t and p.statut = :s", Long.class)
                .setParameter("c", c.getId()).setParameter("t", TypePaiement.CAUTION).setParameter("s", StatutPaiement.VALIDE).getSingleResult() > 0;
    }

    ContratDto dto(Contrat c) { return Outils.contrat(c, cautionPayee(c)); }

    Contrat acces(long utilisateur, long id) {
        Contrat c = Outils.trouver(em, Contrat.class, id);
        Outils.verifier(c.getLocataire().getId() == utilisateur || c.getLogement().getBien().getProprietaire().getId() == utilisateur);
        return c;
    }

    public List<ContratDto> lister(long utilisateur, Role role) {
        String q = role == Role.PROPRIETAIRE ? "select c from Contrat c where c.logement.bien.proprietaire.id = :u order by c.id desc"
                : "select c from Contrat c where c.locataire.id = :u order by c.id desc";
        return em.createQuery(q, Contrat.class).setParameter("u", utilisateur).getResultList().stream().map(this::dto).toList();
    }

    public ContratDto detail(long utilisateur, long id) { return dto(acces(utilisateur, id)); }

    @Transactional
    public ContratDto etablir(long proprietaire, ContratSaisie s) {
        Logement l = Outils.trouver(em, Logement.class, s.logementId());
        Outils.verifier(l.getBien().getProprietaire().getId() == proprietaire);
        List<CodeInvitation> codes = em.createQuery("select c from CodeInvitation c where c.logement.id = :l and c.utilisePar.id = :t and c.statut = :s order by c.id desc", CodeInvitation.class)
                .setParameter("l", l.getId()).setParameter("t", s.locataireId()).setParameter("s", StatutCode.CONFIRME).setMaxResults(1).getResultList();
        if (codes.isEmpty()) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        long enCours = em.createQuery("select count(c) from Contrat c where c.logement.id = :l and c.statut in :s", Long.class)
                .setParameter("l", l.getId()).setParameter("s", List.of(StatutContrat.PROPOSE, StatutContrat.ACCEPTE)).getSingleResult();
        if (enCours > 0) throw new ExceptionMetier(CodeErreur.CONTRAT_EN_COURS);
        if (s.debut() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "debut");
        if (s.dureeMois() < 1 || s.dureeMois() > 120) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "duree");
        if (s.loyerFcfa() == null || s.loyerFcfa().signum() <= 0) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "loyer");
        BigDecimal charges = s.chargesFcfa() == null ? BigDecimal.ZERO : s.chargesFcfa();
        if (charges.signum() < 0) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "charges");
        if (s.jourEcheance() < 1 || s.jourEcheance() > 28) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "jour");
        BigDecimal caution = s.cautionFcfa() == null ? BigDecimal.ZERO : s.cautionFcfa();
        if (caution.signum() < 0) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "caution");
        if (caution.compareTo(s.loyerFcfa().multiply(BigDecimal.valueOf(2))) > 0) throw new ExceptionMetier(CodeErreur.CAUTION_TROP_ELEVEE, "caution");
        Contrat c = new Contrat();
        c.setNumero(Outils.numero(em, "Contrat", "numero", "CT-", 4));
        c.setLogement(l);
        c.setLocataire(codes.get(0).getUtilisePar());
        c.setCodeInvitation(codes.get(0));
        c.setDebut(s.debut());
        c.setDureeMois(s.dureeMois());
        c.setLoyerFcfa(s.loyerFcfa());
        c.setChargesFcfa(charges);
        c.setJourEcheance(s.jourEcheance());
        c.setCautionFcfa(caution);
        c.setStatut(StatutContrat.PROPOSE);
        c.setProposeLe(OffsetDateTime.now());
        em.persist(c);
        em.flush();
        notifications.notifier(c.getLocataire().getId(), "CONTRAT_PROPOSE", "Votre propriétaire vous propose le contrat " + c.getNumero() + ". Consultez-le et acceptez-le.", "CONTRAT", c.getId());
        journal.tracer(proprietaire, "PROPRIETAIRE", "CONTRAT_PROPOSE", "CONTRAT", c.getId(), c.getNumero());
        return dto(c);
    }

    @Transactional
    public ContratDto accepter(long locataire, long id) {
        Contrat c = acces(locataire, id);
        Outils.verifier(c.getLocataire().getId() == locataire);
        Outils.etat(c.getStatut() == StatutContrat.PROPOSE);
        c.setStatut(StatutContrat.ACCEPTE);
        c.setAccepteLe(OffsetDateTime.now());
        BigDecimal montant = c.getLoyerFcfa().add(c.getChargesFcfa());
        for (int i = 0; i < c.getDureeMois(); i++) {
            LocalDate mois = c.getDebut().plusMonths(i);
            Echeance e = new Echeance();
            e.setContrat(c);
            e.setPeriode(String.format("%04d-%02d", mois.getYear(), mois.getMonthValue()));
            e.setMontantFcfa(montant);
            e.setDateLimite(mois.withDayOfMonth(c.getJourEcheance()));
            e.setStatut(StatutEcheance.A_VENIR);
            Outils.actualiser(e);
            em.persist(e);
        }
        notifications.notifier(c.getLogement().getBien().getProprietaire().getId(), "CONTRAT_ACCEPTE",
                Outils.nom(c.getLocataire()) + " a accepté le contrat " + c.getNumero() + ".", "CONTRAT", c.getId());
        journal.tracer(locataire, "LOCATAIRE", "CONTRAT_ACCEPTE", "CONTRAT", c.getId(), c.getNumero());
        return dto(c);
    }

    @Transactional
    public ContratDto refuser(long locataire, long id) {
        Contrat c = acces(locataire, id);
        Outils.verifier(c.getLocataire().getId() == locataire);
        Outils.etat(c.getStatut() == StatutContrat.PROPOSE);
        c.setStatut(StatutContrat.REFUSE);
        notifications.notifier(c.getLogement().getBien().getProprietaire().getId(), "CONTRAT_REFUSE",
                Outils.nom(c.getLocataire()) + " a refusé le contrat " + c.getNumero() + ".", "CONTRAT", c.getId());
        journal.tracer(locataire, "LOCATAIRE", "CONTRAT_REFUSE", "CONTRAT", c.getId(), c.getNumero());
        return dto(c);
    }

    @Transactional
    public ContratDto resilier(long proprietaire, long id) {
        Contrat c = acces(proprietaire, id);
        Outils.verifier(c.getLogement().getBien().getProprietaire().getId() == proprietaire);
        Outils.etat(c.getStatut() == StatutContrat.PROPOSE || c.getStatut() == StatutContrat.ACCEPTE);
        c.setStatut(StatutContrat.RESILIE);
        c.setResilieLe(OffsetDateTime.now());
        c.getLogement().setStatut(StatutLogement.LIBRE);
        notifications.notifier(c.getLocataire().getId(), "CONTRAT_RESILIE", "Le contrat " + c.getNumero() + " a été résilié par le propriétaire.", "CONTRAT", c.getId());
        journal.tracer(proprietaire, "PROPRIETAIRE", "CONTRAT_RESILIE", "CONTRAT", c.getId(), c.getNumero());
        return dto(c);
    }

    public FichierDto pdf(long utilisateur, long id) {
        Contrat c = acces(utilisateur, id);
        Logement l = c.getLogement();
        Bien b = l.getBien();
        Utilisateur p = b.getProprietaire();
        Utilisateur t = c.getLocataire();
        PdfSimple pdf = new PdfSimple()
                .titre("Contrat de bail " + c.getNumero())
                .texte("Statut : " + libelle(c.getStatut()) + (c.getAccepteLe() != null ? " le " + c.getAccepteLe().atZoneSameInstant(Outils.ABIDJAN).format(JOUR) : ""))
                .espace().sousTitre("Les parties")
                .ligne("Propriétaire", Outils.nom(p) + " · " + p.getTelephone())
                .ligne("Locataire", Outils.nom(t) + " · " + t.getTelephone())
                .espace().sousTitre("Le logement")
                .ligne("Bien", b.getNom())
                .ligne("Logement", l.getNom() + (l.getNombrePieces() != null ? " · " + l.getNombrePieces() + " pièce(s)" : "") + (Boolean.TRUE.equals(l.getMeuble()) ? " · meublé" : ""))
                .ligne("Adresse", Outils.adresse(b))
                .espace().sousTitre("Les conditions")
                .ligne("Début", c.getDebut().format(JOUR))
                .ligne("Durée", c.getDureeMois() + " mois")
                .ligne("Loyer mensuel", Outils.montant(c.getLoyerFcfa()))
                .ligne("Charges mensuelles", Outils.montant(c.getChargesFcfa()))
                .ligne("Total à payer par mois", Outils.montant(c.getLoyerFcfa().add(c.getChargesFcfa())))
                .ligne("Échéance", "le " + c.getJourEcheance() + " de chaque mois")
                .ligne("Caution", Outils.montant(c.getCautionFcfa()))
                .espace().trait()
                .texte("Le locataire paie le loyer par Mobile Money dans l’application IMMOConnect. Chaque paiement donne une quittance "
                        + "téléchargeable. La caution est plafonnée à deux mois de loyer. Les réclamations et les litiges sont suivis dans l’application.")
                .espace()
                .texte("Document généré par IMMOConnect le " + Outils.aujourdhui().format(JOUR) + ".");
        return new FichierDto("Contrat-" + c.getNumero() + ".pdf", pdf.base64());
    }

    static String libelle(StatutContrat s) {
        return switch (s) {
            case BROUILLON -> "brouillon"; case PROPOSE -> "proposé, en attente d’acceptation"; case ACCEPTE -> "accepté";
            case TERMINE -> "terminé"; case REFUSE -> "refusé"; case RESILIE -> "résilié";
        };
    }
}
