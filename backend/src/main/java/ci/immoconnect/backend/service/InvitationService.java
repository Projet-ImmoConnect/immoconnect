package ci.immoconnect.backend.service;

import ci.immoconnect.backend.entite.*;
import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.*;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
@Transactional
public class InvitationService {
    @PersistenceContext EntityManager em;
    @Inject JournalService journal;
    @Inject NotificationService notifications;
    @Inject ParametresService parametres;

    static CodeInvitationDto dto(CodeInvitation c) {
        Logement l = c.getLogement();
        Utilisateur t = c.getUtilisePar();
        return new CodeInvitationDto(c.getId(), c.getCode(), l.getId(), l.getNom(), l.getBien().getNom(), c.getDestinatairePrevu(),
                c.getCreeLe(), c.getExpireLe(), c.getStatut(), t == null ? null : t.getId(), Outils.nom(t), t == null ? null : t.getTelephone(),
                c.getUtiliseLe());
    }

    private void expirer(CodeInvitation c) {
        if (c.getStatut() == StatutCode.CREE && c.getExpireLe().isBefore(OffsetDateTime.now())) c.setStatut(StatutCode.EXPIRE);
    }

    @Transactional
    public List<CodeInvitationDto> lister(long proprietaire) {
        List<CodeInvitation> l = em.createQuery("select c from CodeInvitation c where c.logement.bien.proprietaire.id = :u order by c.creeLe desc", CodeInvitation.class)
                .setParameter("u", proprietaire).getResultList();
        l.forEach(this::expirer);
        return l.stream().map(InvitationService::dto).toList();
    }

    @Transactional
    public CodeInvitationDto creer(long proprietaire, InvitationDemande d) {
        Logement l = Outils.trouver(em, Logement.class, d.logementId());
        Outils.verifier(l.getBien().getProprietaire().getId() == proprietaire);
        if (l.getBien().getStatut() != StatutBien.PUBLIE) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        if (l.getStatut() == StatutLogement.OCCUPE) throw new ExceptionMetier(CodeErreur.LOGEMENT_OCCUPE);
        em.createQuery("select c from CodeInvitation c where c.logement.id = :l and c.statut = :s", CodeInvitation.class)
                .setParameter("l", l.getId()).setParameter("s", StatutCode.CREE).getResultList().forEach(c -> c.setStatut(StatutCode.ANNULE));
        String code;
        do {
            String a = Outils.aleatoire(9);
            code = a.substring(0, 3) + "-" + a.substring(3, 6) + "-" + a.substring(6);
        } while (em.createQuery("select count(c) from CodeInvitation c where c.code = :c", Long.class).setParameter("c", code).getSingleResult() > 0);
        CodeInvitation c = new CodeInvitation();
        c.setCode(code);
        c.setLogement(l);
        c.setCreePar(em.getReference(Utilisateur.class, proprietaire));
        c.setDestinatairePrevu(Outils.texteFacultatif(d.destinataire(), "destinataire", 120));
        c.setCreeLe(OffsetDateTime.now());
        c.setExpireLe(OffsetDateTime.now().plusDays(parametres.entier("code_invitation_validite_jours", 7)));
        c.setStatut(StatutCode.CREE);
        em.persist(c);
        em.flush();
        journal.tracer(proprietaire, "PROPRIETAIRE", "CODE_CREE", "LOGEMENT", l.getId(), Outils.logement(l));
        return dto(c);
    }

    private CodeInvitation codeDuProprietaire(long proprietaire, long id) {
        CodeInvitation c = Outils.trouver(em, CodeInvitation.class, id);
        Outils.verifier(c.getLogement().getBien().getProprietaire().getId() == proprietaire);
        return c;
    }

    @Transactional
    public CodeInvitationDto annuler(long proprietaire, long id) {
        CodeInvitation c = codeDuProprietaire(proprietaire, id);
        Outils.etat(c.getStatut() == StatutCode.CREE);
        c.setStatut(StatutCode.ANNULE);
        journal.tracer(proprietaire, "PROPRIETAIRE", "CODE_ANNULE", "LOGEMENT", c.getLogement().getId(), c.getCode());
        return dto(c);
    }

    @Transactional
    public CodeInvitationDto confirmer(long proprietaire, long id) {
        CodeInvitation c = codeDuProprietaire(proprietaire, id);
        Outils.etat(c.getStatut() == StatutCode.UTILISE);
        Logement l = c.getLogement();
        if (l.getStatut() == StatutLogement.OCCUPE) throw new ExceptionMetier(CodeErreur.LOGEMENT_OCCUPE);
        c.setStatut(StatutCode.CONFIRME);
        c.setConfirmeLe(OffsetDateTime.now());
        l.setStatut(StatutLogement.OCCUPE);
        Utilisateur t = c.getUtilisePar();
        long existe = em.createQuery("select count(c) from Conversation c where c.logement.id = :l and c.locataire.id = :t", Long.class)
                .setParameter("l", l.getId()).setParameter("t", t.getId()).getSingleResult();
        if (existe == 0) {
            Conversation conv = new Conversation();
            conv.setLogement(l);
            conv.setProprietaire(l.getBien().getProprietaire());
            conv.setLocataire(t);
            em.persist(conv);
        }
        notifications.notifier(t.getId(), "LOCATAIRE_CONFIRME", "Votre propriétaire a confirmé votre arrivée dans " + Outils.logement(l) + ".", "LOGEMENT", l.getId());
        journal.tracer(proprietaire, "PROPRIETAIRE", "LOCATAIRE_CONFIRME", "LOGEMENT", l.getId(), Outils.nom(t) + " · " + Outils.logement(l));
        return dto(c);
    }

    @Transactional
    public CodeInvitationDto refuser(long proprietaire, long id) {
        CodeInvitation c = codeDuProprietaire(proprietaire, id);
        Outils.etat(c.getStatut() == StatutCode.UTILISE);
        c.setStatut(StatutCode.REFUSE);
        notifications.notifier(c.getUtilisePar().getId(), "LOCATAIRE_REFUSE",
                "Le propriétaire n’a pas confirmé votre demande pour " + Outils.logement(c.getLogement()) + ".", "LOGEMENT", c.getLogement().getId());
        journal.tracer(proprietaire, "PROPRIETAIRE", "LOCATAIRE_REFUSE", "LOGEMENT", c.getLogement().getId(), Outils.nom(c.getUtilisePar()));
        return dto(c);
    }

    @Transactional
    public CodeInvitationDto rejoindre(long locataire, String saisie) {
        String brut = saisie == null ? "" : saisie.toUpperCase().replaceAll("[^A-Z0-9]", "");
        if (brut.length() != 9) throw new ExceptionMetier(CodeErreur.CODE_INVALIDE, "code");
        String code = brut.substring(0, 3) + "-" + brut.substring(3, 6) + "-" + brut.substring(6);
        List<CodeInvitation> l = em.createQuery("select c from CodeInvitation c where c.code = :c", CodeInvitation.class).setParameter("c", code).getResultList();
        if (l.isEmpty()) throw new ExceptionMetier(CodeErreur.CODE_INVALIDE, "code");
        CodeInvitation c = l.get(0);
        expirer(c);
        if (c.getStatut() != StatutCode.CREE) throw new ExceptionMetier(CodeErreur.CODE_INVALIDE, "code");
        Logement lg = c.getLogement();
        if (lg.getStatut() == StatutLogement.OCCUPE) throw new ExceptionMetier(CodeErreur.LOGEMENT_OCCUPE, "code");
        Utilisateur t = Outils.trouver(em, Utilisateur.class, locataire);
        c.setStatut(StatutCode.UTILISE);
        c.setUtilisePar(t);
        c.setUtiliseLe(OffsetDateTime.now());
        notifications.notifier(lg.getBien().getProprietaire().getId(), "CODE_UTILISE",
                Outils.nom(t) + " a saisi votre code pour " + Outils.logement(lg) + ". Confirmez-le.", "CODE", c.getId());
        journal.tracer(locataire, "LOCATAIRE", "CODE_UTILISE", "LOGEMENT", lg.getId(), Outils.logement(lg));
        return dto(c);
    }

    public List<LogementLocataireDto> logementsLocataire(long locataire) {
        List<CodeInvitation> codes = em.createQuery("select c from CodeInvitation c where c.utilisePar.id = :u and c.statut in :s order by c.utiliseLe desc", CodeInvitation.class)
                .setParameter("u", locataire).setParameter("s", List.of(StatutCode.UTILISE, StatutCode.CONFIRME, StatutCode.REFUSE)).getResultList();
        return codes.stream().map(c -> {
            Logement l = c.getLogement();
            Bien b = l.getBien();
            Utilisateur p = b.getProprietaire();
            List<Contrat> ct = em.createQuery("select c from Contrat c where c.logement.id = :l and c.locataire.id = :u order by c.id desc", Contrat.class)
                    .setParameter("l", l.getId()).setParameter("u", locataire).setMaxResults(1).getResultList();
            List<Long> conv = em.createQuery("select c.id from Conversation c where c.logement.id = :l and c.locataire.id = :u", Long.class)
                    .setParameter("l", l.getId()).setParameter("u", locataire).getResultList();
            boolean confirme = c.getStatut() == StatutCode.CONFIRME;
            return new LogementLocataireDto(c.getId(), c.getStatut(), l.getId(), l.getNom(), b.getNom(), b.getType(), Outils.adresse(b),
                    Outils.nom(p), confirme ? p.getTelephone() : null, l.getLoyerFcfa(), l.getChargesFcfa(), l.getCautionMois(), l.getNombrePieces(),
                    Boolean.TRUE.equals(l.getMeuble()), ct.isEmpty() ? null : ct.get(0).getId(), ct.isEmpty() ? null : ct.get(0).getStatut(),
                    conv.isEmpty() ? null : conv.get(0));
        }).toList();
    }

    public List<LocataireDto> locataires(long proprietaire) {
        List<CodeInvitation> codes = em.createQuery("select c from CodeInvitation c where c.logement.bien.proprietaire.id = :u and c.statut = :s order by c.confirmeLe desc", CodeInvitation.class)
                .setParameter("u", proprietaire).setParameter("s", StatutCode.CONFIRME).getResultList();
        return codes.stream().map(c -> {
            Utilisateur t = c.getUtilisePar();
            Logement l = c.getLogement();
            List<Contrat> ct = em.createQuery("select c from Contrat c where c.logement.id = :l and c.locataire.id = :u order by c.id desc", Contrat.class)
                    .setParameter("l", l.getId()).setParameter("u", t.getId()).setMaxResults(1).getResultList();
            return new LocataireDto(t.getId(), Outils.nom(t), t.getTelephone(), t.getEmail(), Boolean.TRUE.equals(t.getPieceExaminee()),
                    l.getId(), l.getNom(), l.getBien().getNom(), ct.isEmpty() ? null : ct.get(0).getId(), ct.isEmpty() ? null : ct.get(0).getStatut());
        }).toList();
    }
}
