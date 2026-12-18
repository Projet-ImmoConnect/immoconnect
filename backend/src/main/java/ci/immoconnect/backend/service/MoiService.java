package ci.immoconnect.backend.service;

import ci.immoconnect.backend.depot.UtilisateurRepository;
import ci.immoconnect.backend.entite.Notification;
import ci.immoconnect.backend.entite.Preferences;
import ci.immoconnect.backend.entite.Utilisateur;
import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.backend.securite.Hachage;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.enums.StatutCompte;
import ci.immoconnect.commun.enums.StatutContrat;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@ApplicationScoped
public class MoiService {
    @PersistenceContext EntityManager em;
    @Inject UtilisateurRepository utilisateurs;
    @Inject Hachage hachage;
    @Inject JournalService journal;

    public static Profil profil(Utilisateur u) {
        return new Profil(u.getId(), u.getTelephone(), u.getEmail(), u.getNom(), u.getPrenom(), u.getRole(), u.getStatut(),
                Boolean.TRUE.equals(u.getPieceExaminee()));
    }

    private Utilisateur moi(long id) { return utilisateurs.parId(id).orElseThrow(() -> new ExceptionMetier(CodeErreur.NON_CONNECTE)); }

    public Profil lire(long id) { return profil(moi(id)); }

    @Transactional
    public Profil modifier(long id, ProfilModif m) {
        Utilisateur u = moi(id);
        u.setNom(Validation.texte(m.nom(), "nom", 80));
        u.setPrenom(Validation.texte(m.prenom(), "prenom", 80));
        String email = Validation.emailFacultatif(m.email());
        if (email != null && !email.equalsIgnoreCase(u.getEmail()) && utilisateurs.emailUtilise(email))
            throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "email");
        u.setEmail(email);
        journal.tracer(id, u.getRole().name(), "PROFIL_MODIFIE", "UTILISATEUR", id, null);
        return profil(u);
    }

    @Transactional
    public void changerMotDePasse(long id, ChangementMotDePasse c) {
        Utilisateur u = moi(id);
        if (!hachage.verifier(c.ancien(), u.getMotDePasseHache())) throw new ExceptionMetier(CodeErreur.IDENTIFIANTS_INCORRECTS, "ancien");
        Validation.motDePasse(c.nouveau(), "nouveau");
        u.setMotDePasseHache(hachage.hacher(c.nouveau()));
        journal.tracer(id, u.getRole().name(), "MOT_DE_PASSE_CHANGE", "UTILISATEUR", id, null);
    }

    public PreferencesDto preferences(long id) {
        Preferences p = em.find(Preferences.class, id);
        if (p == null) return new PreferencesDto("fr", true, true, true, true);
        return new PreferencesDto(p.getLangue(), p.getAlerteLoyers(), p.getAlerteMessages(), p.getRappelsEcheance(), p.getAlerteDemandes());
    }

    @Transactional
    public PreferencesDto modifierPreferences(long id, PreferencesDto d) {
        Preferences p = em.find(Preferences.class, id);
        if (p == null) { p = new Preferences(); p.setUtilisateur(em.getReference(Utilisateur.class, id)); em.persist(p); }
        p.setLangue(d.langue() == null ? "fr" : d.langue());
        p.setAlerteLoyers(d.alerteLoyers()); p.setAlerteMessages(d.alerteMessages());
        p.setRappelsEcheance(d.rappelsEcheance()); p.setAlerteDemandes(d.alerteDemandes());
        return preferences(id);
    }

    public Resume resume(long id, Role role) {
        LocalDate debutMois = LocalDate.now(ZoneId.of("Africa/Abidjan")).withDayOfMonth(1);
        OffsetDateTime depuis = debutMois.atStartOfDay(ZoneId.of("Africa/Abidjan")).toOffsetDateTime();
        long nonLues = compter("select count(n) from Notification n where n.utilisateur.id = :u and n.lue = false", id);
        if (role == Role.PROPRIETAIRE) {
            long biens = compter("select count(b) from Bien b where b.proprietaire.id = :u", id);
            long logements = compter("select count(l) from Logement l where l.bien.proprietaire.id = :u", id);
            long occupes = compter("select count(l) from Logement l where l.bien.proprietaire.id = :u and l.statut = ci.immoconnect.commun.enums.StatutLogement.OCCUPE", id);
            BigDecimal encaisse = em.createQuery("select coalesce(sum(p.montantFcfa), 0) from Paiement p where p.contrat.logement.bien.proprietaire.id = :u "
                    + "and p.statut = ci.immoconnect.commun.enums.StatutPaiement.VALIDE and p.valideLe >= :d", BigDecimal.class)
                    .setParameter("u", id).setParameter("d", depuis).getSingleResult();
            long retards = compter("select count(e) from Echeance e where e.contrat.logement.bien.proprietaire.id = :u and e.statut = ci.immoconnect.commun.enums.StatutEcheance.EN_RETARD", id);
            long contrats = compter("select count(c) from Contrat c where c.logement.bien.proprietaire.id = :u and c.statut = ci.immoconnect.commun.enums.StatutContrat.ACCEPTE", id);
            return new Resume(biens, logements, occupes, encaisse, retards, contrats, nonLues);
        }
        long contrats = compter("select count(c) from Contrat c where c.locataire.id = :u and c.statut = ci.immoconnect.commun.enums.StatutContrat.ACCEPTE", id);
        long retards = compter("select count(e) from Echeance e where e.contrat.locataire.id = :u and e.statut = ci.immoconnect.commun.enums.StatutEcheance.EN_RETARD", id);
        return new Resume(0, contrats, contrats, BigDecimal.ZERO, retards, contrats, nonLues);
    }

    public List<NotificationDto> notifications(long id, boolean nonLuesSeulement, int page, int taille) {
        String q = "select n from Notification n where n.utilisateur.id = :u" + (nonLuesSeulement ? " and n.lue = false" : "") + " order by n.creeeLe desc";
        return em.createQuery(q, Notification.class).setParameter("u", id)
                .setFirstResult(Math.max(page, 0) * taille).setMaxResults(taille).getResultList().stream()
                .map(n -> new NotificationDto(n.getId(), n.getType(), n.getTexte(), n.getObjetType(), n.getObjetId(), n.getLue(), n.getCreeeLe()))
                .toList();
    }

    @Transactional
    public void marquerLue(long id, long notificationId) {
        Notification n = em.find(Notification.class, notificationId);
        if (n == null) throw new ExceptionMetier(CodeErreur.INTROUVABLE);
        if (!n.getUtilisateur().getId().equals(id)) throw new ExceptionMetier(CodeErreur.ACCES_REFUSE);
        n.setLue(Boolean.TRUE);
    }

    @Transactional
    public void toutMarquerLu(long id) {
        em.createQuery("update Notification n set n.lue = true where n.utilisateur.id = :u and n.lue = false").setParameter("u", id).executeUpdate();
    }

    private long compter(String jpql, long id) {
        return em.createQuery(jpql, Long.class).setParameter("u", id).getSingleResult();
    }

    @Transactional
    public void supprimer(long id, String motDePasse) {
        Utilisateur u = moi(id);
        if (motDePasse == null || !hachage.verifier(motDePasse, u.getMotDePasseHache())) throw new ExceptionMetier(CodeErreur.IDENTIFIANTS_INCORRECTS, "motDePasse");
        long enCours = em.createQuery("select count(c) from Contrat c where (c.locataire.id = :u or c.logement.bien.proprietaire.id = :u) and c.statut in :s", Long.class)
                .setParameter("u", id).setParameter("s", List.of(StatutContrat.PROPOSE, StatutContrat.ACCEPTE))
                .getSingleResult();
        if (enCours > 0) throw new ExceptionMetier(CodeErreur.CONTRAT_EN_COURS);
        em.createQuery("update Utilisateur u set u.statut = :s, u.supprimeLe = :d where u.id = :id")
                .setParameter("s", StatutCompte.SUPPRIME).setParameter("d", OffsetDateTime.now()).setParameter("id", id).executeUpdate();
        journal.tracer(id, u.getRole().name(), "COMPTE_SUPPRIME", "UTILISATEUR", id, null);
    }
}
