package ci.immoconnect.backendadmin.service;

import ci.immoconnect.backendadmin.entite.Administrateur;
import ci.immoconnect.backendadmin.erreurs.ExceptionMetier;
import ci.immoconnect.backendadmin.securite.Hachage;
import ci.immoconnect.backendadmin.securite.ServiceJetonAdmin;
import ci.immoconnect.commun.dto.ChangementMotDePasse;
import ci.immoconnect.commun.dto.MembreEquipe;
import ci.immoconnect.commun.dto.MotDePasseProvisoire;
import ci.immoconnect.commun.dto.NouvelAdministrateur;
import ci.immoconnect.commun.dto.ProfilAdministrateur;
import ci.immoconnect.commun.dto.SessionAdministrateur;
import ci.immoconnect.commun.enums.StatutAdministrateur;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.security.SecureRandom;
import java.util.List;

@ApplicationScoped
public class EquipeService {
    private static final SecureRandom HASARD = new SecureRandom();
    private static final String LETTRES = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String CHIFFRES = "23456789";

    @PersistenceContext(unitName = "immoconnect-admin") EntityManager em;
    @Inject Hachage hachage;
    @Inject JournalAdminService journal;
    @Inject ServiceJetonAdmin jetons;

    static ProfilAdministrateur profil(Administrateur a) {
        return new ProfilAdministrateur(a.getId(), a.getTelephone(), a.getNom(), a.getPrenom(), Boolean.TRUE.equals(a.getDoitChangerMotDePasse()));
    }

    static Administrateur parTelephone(EntityManager em, String telephone) {
        return em.createQuery("select a from Administrateur a where a.telephone = :t", Administrateur.class)
                .setParameter("t", telephone).getResultStream().findFirst().orElse(null);
    }

    private Administrateur trouver(long id) {
        Administrateur a = em.find(Administrateur.class, id);
        if (a == null) throw new ExceptionMetier(CodeErreur.INTROUVABLE);
        return a;
    }

    public ProfilAdministrateur moi(long id) { return profil(trouver(id)); }

    public List<MembreEquipe> lister(long moi) {
        return em.createQuery("select a from Administrateur a left join fetch a.creePar order by a.creeLe", Administrateur.class)
                .getResultList().stream()
                .map(a -> new MembreEquipe(a.getId(), a.getTelephone(), a.getNom(), a.getPrenom(), a.getStatut(),
                        Boolean.TRUE.equals(a.getDoitChangerMotDePasse()), a.getDerniereConnexion(),
                        a.getCreePar() == null ? null : a.getCreePar().getPrenom() + " " + a.getCreePar().getNom(),
                        a.getId() == moi))
                .toList();
    }

    @Transactional
    public MotDePasseProvisoire creer(long moi, NouvelAdministrateur d) {
        String tel = Validation.telephone(d.telephone());
        String nom = Validation.texte(d.nom(), "nom", 80);
        String prenom = Validation.texte(d.prenom(), "prenom", 80);
        if (parTelephone(em, tel) != null) throw new ExceptionMetier(CodeErreur.TELEPHONE_DEJA_UTILISE, "telephone");
        String provisoire = motDePasseProvisoire();
        Administrateur a = new Administrateur();
        a.setTelephone(tel);
        a.setNom(nom);
        a.setPrenom(prenom);
        a.setMotDePasseHache(hachage.hacher(provisoire));
        a.setDoitChangerMotDePasse(Boolean.TRUE);
        a.setCreePar(em.getReference(Administrateur.class, moi));
        em.persist(a);
        em.flush();
        journal.tracer(moi, "ADMINISTRATEUR_CREE", "ADMINISTRATEUR", a.getId(), prenom + " " + nom);
        return new MotDePasseProvisoire(a.getId(), provisoire);
    }

    @Transactional
    public MotDePasseProvisoire nouveauProvisoire(long moi, long id) {
        if (moi == id) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        Administrateur a = trouver(id);
        String provisoire = motDePasseProvisoire();
        a.setMotDePasseHache(hachage.hacher(provisoire));
        a.setDoitChangerMotDePasse(Boolean.TRUE);
        a.setTentativesEchouees(0);
        a.setVerrouilleJusquA(null);
        journal.tracer(moi, "MOT_DE_PASSE_PROVISOIRE_DONNE", "ADMINISTRATEUR", id, null);
        return new MotDePasseProvisoire(id, provisoire);
    }

    @Transactional
    public void changerStatut(long moi, long id, StatutAdministrateur statut) {
        if (moi == id) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        Administrateur a = trouver(id);
        if (a.getStatut() == statut) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        if (statut == StatutAdministrateur.SUSPENDU) {
            long actifs = em.createQuery("select count(a) from Administrateur a where a.statut = ci.immoconnect.commun.enums.StatutAdministrateur.ACTIF", Long.class)
                    .getSingleResult();
            if (actifs <= 1) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        }
        a.setStatut(statut);
        journal.tracer(moi, statut == StatutAdministrateur.SUSPENDU ? "ADMINISTRATEUR_SUSPENDU" : "ADMINISTRATEUR_REACTIVE",
                "ADMINISTRATEUR", id, null);
    }

    @Transactional
    public SessionAdministrateur changerMotDePasse(long moi, ChangementMotDePasse c) {
        Administrateur a = trouver(moi);
        if (!hachage.verifier(c.ancien(), a.getMotDePasseHache())) throw new ExceptionMetier(CodeErreur.IDENTIFIANTS_INCORRECTS, "ancien");
        Validation.motDePasse(c.nouveau(), "nouveau");
        if (c.nouveau().equals(c.ancien())) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "nouveau");
        a.setMotDePasseHache(hachage.hacher(c.nouveau()));
        a.setDoitChangerMotDePasse(Boolean.FALSE);
        journal.tracer(moi, "MOT_DE_PASSE_CHANGE", "ADMINISTRATEUR", moi, null);
        return new SessionAdministrateur(jetons.creer(moi, false), profil(a));
    }

    private static String motDePasseProvisoire() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            String source = (i % 4 == 3) ? CHIFFRES : LETTRES;
            sb.append(source.charAt(HASARD.nextInt(source.length())));
        }
        return sb.toString();
    }
}
