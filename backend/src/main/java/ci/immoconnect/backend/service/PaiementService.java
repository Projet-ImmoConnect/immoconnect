package ci.immoconnect.backend.service;

import ci.immoconnect.backend.entite.*;
import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.backend.paiement.PasserelleDePaiement;
import ci.immoconnect.backend.paiement.ReponseOperateur;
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
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@ApplicationScoped
@Transactional
public class PaiementService {
    private static final DateTimeFormatter JOUR_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");
    @PersistenceContext EntityManager em;
    @Inject JournalService journal;
    @Inject NotificationService notifications;
    @Inject PasserelleDePaiement passerelle;
    @Inject ContratService contrats;

    @Transactional
    public List<EcheanceDto> echeances(long utilisateur, Role role, Long contratId) {
        String q = (role == Role.PROPRIETAIRE ? "select e from Echeance e where e.contrat.logement.bien.proprietaire.id = :u"
                : "select e from Echeance e where e.contrat.locataire.id = :u")
                + " and e.contrat.statut in :s" + (contratId != null ? " and e.contrat.id = :c" : "") + " order by e.dateLimite, e.id";
        var requete = em.createQuery(q, Echeance.class).setParameter("u", utilisateur)
                .setParameter("s", List.of(StatutContrat.ACCEPTE, StatutContrat.RESILIE, StatutContrat.TERMINE));
        if (contratId != null) requete.setParameter("c", contratId);
        List<Echeance> l = requete.getResultList();
        l.forEach(Outils::actualiser);
        return l.stream().map(e -> Outils.echeance(e, paiementValide(e))).toList();
    }

    private Long paiementValide(Echeance e) {
        if (e.getStatut() != StatutEcheance.PAYE) return null;
        List<Long> p = em.createQuery("select p.id from Paiement p where p.echeance.id = :e and p.statut = :s", Long.class)
                .setParameter("e", e.getId()).setParameter("s", StatutPaiement.VALIDE).setMaxResults(1).getResultList();
        return p.isEmpty() ? null : p.get(0);
    }

    @Transactional
    public PaiementDto payer(long locataire, PaiementDemande d) {
        if (d.operateur() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "operateur");
        String numero = Validation.telephone(d.numeroPayeur());
        Utilisateur moi = Outils.trouver(em, Utilisateur.class, locataire);
        String nomPayeur = d.nomPayeur() == null || d.nomPayeur().isBlank() ? Outils.nom(moi) : Validation.texte(d.nomPayeur(), "nomPayeur", 160);
        Contrat c;
        Echeance e = null;
        BigDecimal montant;
        TypePaiement type = d.type() == null ? TypePaiement.LOYER : d.type();
        if (type == TypePaiement.LOYER) {
            if (d.echeanceId() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "echeance");
            e = Outils.trouver(em, Echeance.class, d.echeanceId());
            c = e.getContrat();
            Outils.verifier(c.getLocataire().getId() == locataire);
            if (e.getStatut() == StatutEcheance.PAYE) throw new ExceptionMetier(CodeErreur.DEJA_PAYE);
            Outils.etat(c.getStatut() == StatutContrat.ACCEPTE);
            montant = e.getMontantFcfa();
        } else {
            if (d.contratId() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "contrat");
            c = Outils.trouver(em, Contrat.class, d.contratId());
            Outils.verifier(c.getLocataire().getId() == locataire);
            Outils.etat(c.getStatut() == StatutContrat.ACCEPTE);
            if (contrats.cautionPayee(c)) throw new ExceptionMetier(CodeErreur.DEJA_PAYE);
            montant = c.getCautionFcfa();
        }
        Paiement p = new Paiement();
        p.setReference(Outils.numero(em, "Paiement", "reference", "PAY-", 6));
        p.setContrat(c);
        p.setEcheance(e);
        p.setType(type);
        p.setMontantFcfa(montant);
        p.setOperateur(d.operateur());
        p.setNumeroPayeur(numero);
        p.setNomPayeur(nomPayeur);
        p.setSimule(Boolean.TRUE);
        p.setStatut(StatutPaiement.INITIE);
        p.setInitieLe(OffsetDateTime.now());
        em.persist(p);
        em.flush();
        ReponseOperateur r = passerelle.debiter(d.operateur(), numero, montant, p.getReference());
        if (!r.accepte()) {
            p.setStatut(StatutPaiement.ECHOUE);
            journal.tracer(locataire, "LOCATAIRE", "PAIEMENT_ECHOUE", "PAIEMENT", null, p.getReference());
            throw new ExceptionMetier(CodeErreur.PAIEMENT_REFUSE);
        }
        p.setReferenceOperateur(r.referenceOperateur());
        p.setStatut(StatutPaiement.VALIDE);
        p.setValideLe(OffsetDateTime.now());
        if (e != null) e.setStatut(StatutEcheance.PAYE);
        Recu recu = new Recu();
        recu.setPaiement(p);
        recu.setType(type == TypePaiement.LOYER ? TypeRecu.QUITTANCE_LOYER : TypeRecu.RECU_CAUTION);
        recu.setNumero(Outils.numero(em, "Recu", "numero", type == TypePaiement.LOYER ? "QT-" : "RC-", 6));
        String verif;
        do { verif = Outils.aleatoire(10); }
        while (em.createQuery("select count(r) from Recu r where r.codeVerification = :v", Long.class).setParameter("v", verif).getSingleResult() > 0);
        recu.setCodeVerification(verif);
        recu.setCheminPdf("recus/" + recu.getNumero() + ".pdf");
        recu.setGenereLe(OffsetDateTime.now());
        em.persist(recu);
        em.flush();
        String quoi = type == TypePaiement.LOYER ? "le loyer de " + Outils.periode(e.getPeriode()) : "la caution";
        notifications.notifier(c.getLogement().getBien().getProprietaire().getId(), "PAIEMENT_RECU",
                Outils.nom(c.getLocataire()) + " a payé " + quoi + " (" + Outils.montant(montant) + ").", "PAIEMENT", p.getId());
        notifications.notifier(locataire, "PAIEMENT_VALIDE", "Paiement de " + quoi + " validé. Votre reçu est disponible.", "PAIEMENT", p.getId());
        journal.tracer(locataire, "LOCATAIRE", "PAIEMENT_VALIDE", "PAIEMENT", p.getId(), p.getReference() + " · " + Outils.montant(montant));
        em.flush();
        return Outils.paiement(p, recu);
    }

    private Paiement accesPaiement(long utilisateur, long id) {
        Paiement p = Outils.trouver(em, Paiement.class, id);
        Contrat c = p.getContrat();
        Outils.verifier(c.getLocataire().getId() == utilisateur || c.getLogement().getBien().getProprietaire().getId() == utilisateur);
        return p;
    }

    private Recu recuDe(Paiement p) {
        List<Recu> r = em.createQuery("select r from Recu r where r.paiement.id = :p", Recu.class).setParameter("p", p.getId()).getResultList();
        return r.isEmpty() ? null : r.get(0);
    }

    public List<PaiementDto> paiements(long utilisateur, Role role) {
        String q = role == Role.PROPRIETAIRE ? "select p from Paiement p where p.contrat.logement.bien.proprietaire.id = :u order by p.initieLe desc"
                : "select p from Paiement p where p.contrat.locataire.id = :u order by p.initieLe desc";
        return em.createQuery(q, Paiement.class).setParameter("u", utilisateur).getResultList().stream()
                .map(p -> Outils.paiement(p, recuDe(p))).toList();
    }

    public PaiementDto paiement(long utilisateur, long id) {
        Paiement p = accesPaiement(utilisateur, id);
        return Outils.paiement(p, recuDe(p));
    }

    public List<RecuDto> recus(long utilisateur, Role role) {
        String q = role == Role.PROPRIETAIRE ? "select r from Recu r where r.paiement.contrat.logement.bien.proprietaire.id = :u order by r.genereLe desc"
                : "select r from Recu r where r.paiement.contrat.locataire.id = :u order by r.genereLe desc";
        return em.createQuery(q, Recu.class).setParameter("u", utilisateur).getResultList().stream().map(Outils::recu).toList();
    }

    @Transactional
    public FichierDto recuPdf(long utilisateur, long id) {
        Recu r = Outils.trouver(em, Recu.class, id);
        Paiement p = accesPaiement(utilisateur, r.getPaiement().getId());
        r.setTelechargements(r.getTelechargements() + 1);
        Contrat c = p.getContrat();
        Logement l = c.getLogement();
        boolean quittance = r.getType() == TypeRecu.QUITTANCE_LOYER;
        PdfSimple pdf = new PdfSimple()
                .titre(quittance ? "Quittance de loyer" : "Reçu de caution")
                .texte("N° " + r.getNumero() + " · code de vérification " + r.getCodeVerification())
                .espace().sousTitre("Paiement")
                .ligne("Montant", Outils.montant(p.getMontantFcfa()))
                .ligne(quittance ? "Période" : "Objet", quittance ? Outils.periode(p.getEcheance().getPeriode()) : "Caution du contrat " + c.getNumero())
                .ligne("Payé le", p.getValideLe().atZoneSameInstant(Outils.ABIDJAN).format(JOUR_HEURE))
                .ligne("Moyen", libelle(p.getOperateur()) + " · " + p.getNumeroPayeur())
                .ligne("Référence", p.getReference() + " · " + p.getReferenceOperateur())
                .espace().sousTitre("Location")
                .ligne("Locataire", Outils.nom(c.getLocataire()))
                .ligne("Propriétaire", Outils.nom(l.getBien().getProprietaire()))
                .ligne("Logement", Outils.logement(l))
                .ligne("Adresse", Outils.adresse(l.getBien()))
                .ligne("Contrat", c.getNumero())
                .espace().trait()
                .texte(quittance ? "Le propriétaire reconnaît avoir reçu du locataire la somme indiquée pour le loyer et les charges de la période."
                        : "Le propriétaire reconnaît avoir reçu la caution indiquée. Elle sera rendue en fin de bail, sauf retenue justifiée.")
                .texte("Paiement simulé (démonstration IMMOConnect) : aucun argent réel n’a été débité.");
        return new FichierDto(r.getNumero() + ".pdf", pdf.base64());
    }

    static String libelle(Operateur o) {
        return switch (o) { case ORANGE_MONEY -> "Orange Money"; case MTN_MOMO -> "MTN MoMo"; case MOOV_MONEY -> "Moov Money"; case WAVE -> "Wave"; };
    }

    public CompteReceptionDto compteReception(long proprietaire) {
        List<CompteReception> l = em.createQuery("select c from CompteReception c where c.proprietaire.id = :u and c.actif = true order by c.id desc", CompteReception.class)
                .setParameter("u", proprietaire).setMaxResults(1).getResultList();
        if (l.isEmpty()) return null;
        CompteReception c = l.get(0);
        return new CompteReceptionDto(c.getId(), c.getOperateur(), c.getNumero(), c.getTitulaire(), true, c.getEnregistreLe());
    }

    @Transactional
    public CompteReceptionDto enregistrerCompte(long proprietaire, CompteReceptionDto d) {
        if (d.operateur() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "operateur");
        String numero = Validation.telephone(d.numero());
        String titulaire = Validation.texte(d.titulaire(), "titulaire", 160);
        em.createQuery("select c from CompteReception c where c.proprietaire.id = :u and c.actif = true", CompteReception.class)
                .setParameter("u", proprietaire).getResultList().forEach(c -> c.setActif(Boolean.FALSE));
        CompteReception c = new CompteReception();
        c.setProprietaire(em.getReference(Utilisateur.class, proprietaire));
        c.setOperateur(d.operateur());
        c.setNumero(numero);
        c.setTitulaire(titulaire);
        c.setActif(Boolean.TRUE);
        c.setEnregistreLe(OffsetDateTime.now());
        em.persist(c);
        journal.tracer(proprietaire, "PROPRIETAIRE", "COMPTE_RECEPTION_MODIFIE", "UTILISATEUR", proprietaire, libelle(d.operateur()));
        return new CompteReceptionDto(null, c.getOperateur(), c.getNumero(), c.getTitulaire(), true, c.getEnregistreLe());
    }

    public List<PlanDto> plans() {
        return em.createQuery("select p from PlanAbonnement p where p.actif = true order by p.prixMensuelFcfa", PlanAbonnement.class).getResultList().stream()
                .map(p -> new PlanDto(p.getId(), p.getNom(), p.getBiensMax(), p.getPrixMensuelFcfa(), p.getDureeMois(), true, 0)).toList();
    }

    @Transactional
    public AbonnementDto abonnement(long proprietaire) {
        long publies = em.createQuery("select count(b) from Bien b where b.proprietaire.id = :u and b.statut = :s", Long.class)
                .setParameter("u", proprietaire).setParameter("s", StatutBien.PUBLIE).getSingleResult();
        List<Abonnement> l = em.createQuery("select a from Abonnement a where a.proprietaire.id = :u and a.statut in :s order by a.id desc", Abonnement.class)
                .setParameter("u", proprietaire).setParameter("s", List.of(StatutAbonnement.ACTIF, StatutAbonnement.ESSAI)).setMaxResults(1).getResultList();
        if (!l.isEmpty() && l.get(0).getFin() != null && l.get(0).getFin().isBefore(Outils.aujourdhui())) {
            l.get(0).setStatut(StatutAbonnement.EXPIRE);
            l = List.of();
        }
        if (l.isEmpty()) {
            List<PlanAbonnement> g = em.createQuery("select p from PlanAbonnement p where p.prixMensuelFcfa = 0 order by p.id", PlanAbonnement.class).setMaxResults(1).getResultList();
            PlanAbonnement p = g.isEmpty() ? null : g.get(0);
            return new AbonnementDto(null, p == null ? 0 : p.getId(), p == null ? "Gratuit" : p.getNom(), StatutAbonnement.ACTIF, null, null, null,
                    p == null ? Integer.valueOf(1) : p.getBiensMax(), publies, null, BigDecimal.ZERO);
        }
        Abonnement a = l.get(0);
        return new AbonnementDto(a.getId(), a.getPlan().getId(), a.getPlan().getNom(), a.getStatut(), a.getDebut(), a.getFin(), a.getReferencePaiement(),
                a.getPlan().getBiensMax(), publies, null, a.getPlan().getPrixMensuelFcfa());
    }

    @Transactional
    public AbonnementDto souscrire(long proprietaire, SouscriptionDemande d) {
        PlanAbonnement plan = Outils.trouver(em, PlanAbonnement.class, d.planId());
        if (!Boolean.TRUE.equals(plan.getActif())) throw new ExceptionMetier(CodeErreur.PLAN_INDISPONIBLE);
        String reference = null;
        if (plan.getPrixMensuelFcfa().signum() > 0) {
            if (d.operateur() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "operateur");
            String numero = Validation.telephone(d.numeroPayeur());
            reference = "AB-" + Outils.aleatoire(8);
            BigDecimal total = plan.getPrixMensuelFcfa().multiply(BigDecimal.valueOf(plan.getDureeMois()));
            ReponseOperateur r = passerelle.debiter(d.operateur(), numero, total, reference);
            if (!r.accepte()) throw new ExceptionMetier(CodeErreur.PAIEMENT_REFUSE);
        }
        em.createQuery("select a from Abonnement a where a.proprietaire.id = :u and a.statut in :s", Abonnement.class)
                .setParameter("u", proprietaire).setParameter("s", List.of(StatutAbonnement.ACTIF, StatutAbonnement.ESSAI))
                .getResultList().forEach(a -> a.setStatut(StatutAbonnement.EXPIRE));
        Abonnement a = new Abonnement();
        a.setProprietaire(em.getReference(Utilisateur.class, proprietaire));
        a.setPlan(plan);
        a.setStatut(StatutAbonnement.ACTIF);
        a.setDebut(Outils.aujourdhui());
        a.setFin(Outils.aujourdhui().plusMonths(plan.getDureeMois()));
        a.setReferencePaiement(reference);
        a.setCreeLe(OffsetDateTime.now());
        em.persist(a);
        notifications.notifier(proprietaire, "ABONNEMENT", "Abonnement " + plan.getNom() + " actif jusqu’au "
                + a.getFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".", "ABONNEMENT", null);
        journal.tracer(proprietaire, "PROPRIETAIRE", "ABONNEMENT_SOUSCRIT", "ABONNEMENT", null, plan.getNom());
        em.flush();
        return abonnement(proprietaire);
    }
}
