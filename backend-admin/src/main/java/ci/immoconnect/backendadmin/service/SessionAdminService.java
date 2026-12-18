package ci.immoconnect.backendadmin.service;

import ci.immoconnect.backendadmin.entite.Administrateur;
import ci.immoconnect.backendadmin.erreurs.ExceptionMetier;
import ci.immoconnect.backendadmin.securite.Hachage;
import ci.immoconnect.backendadmin.securite.ServiceJetonAdmin;
import ci.immoconnect.commun.dto.ConnexionAdministrateur;
import ci.immoconnect.commun.dto.SessionAdministrateur;
import ci.immoconnect.commun.enums.StatutAdministrateur;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;

@ApplicationScoped
public class SessionAdminService {
    @PersistenceContext(unitName = "immoconnect-admin") EntityManager em;
    @Inject Hachage hachage;
    @Inject ServiceJetonAdmin jetons;
    @Inject JournalAdminService journal;
    @Inject ParametresService parametres;

    private String factice;
    private String hacheFactice() {
        if (factice == null) factice = hachage.hacher("compte-inexistant");
        return factice;
    }

    @Transactional(dontRollbackOn = ExceptionMetier.class)
    public SessionAdministrateur connecter(ConnexionAdministrateur d) {
        String tel = d.telephone() == null ? "" : d.telephone().replaceAll("\\s", "");
        Administrateur a = EquipeService.parTelephone(em, tel);
        if (a == null) {
            hachage.verifier("x", hacheFactice());
            journal.tracerToujours(null, "CONNEXION_ECHOUEE", "ADMINISTRATEUR", null, "numéro inconnu");
            throw new ExceptionMetier(CodeErreur.IDENTIFIANTS_INCORRECTS);
        }
        OffsetDateTime maintenant = OffsetDateTime.now();
        if (a.getVerrouilleJusquA() != null && a.getVerrouilleJusquA().isAfter(maintenant))
            throw new ExceptionMetier(CodeErreur.COMPTE_VERROUILLE);
        if (!hachage.verifier(d.motDePasse(), a.getMotDePasseHache())) {
            int echecs = a.getTentativesEchouees() + 1;
            a.setTentativesEchouees(echecs);
            if (echecs >= parametres.entier("connexion_tentatives_max", 5)) {
                a.setVerrouilleJusquA(maintenant.plusMinutes(parametres.entier("connexion_verrouillage_minutes", 15)));
                a.setTentativesEchouees(0);
                journal.tracer(a.getId(), "CONNEXION_BLOQUEE", "ADMINISTRATEUR", a.getId(), null);
                throw new ExceptionMetier(CodeErreur.COMPTE_VERROUILLE);
            }
            journal.tracer(a.getId(), "CONNEXION_ECHOUEE", "ADMINISTRATEUR", a.getId(), null);
            throw new ExceptionMetier(CodeErreur.IDENTIFIANTS_INCORRECTS);
        }
        if (a.getStatut() == StatutAdministrateur.SUSPENDU) throw new ExceptionMetier(CodeErreur.COMPTE_SUSPENDU);
        a.setTentativesEchouees(0);
        a.setVerrouilleJusquA(null);
        a.setDerniereConnexion(maintenant);
        journal.tracer(a.getId(), "CONNEXION", "ADMINISTRATEUR", a.getId(), null);
        boolean provisoire = Boolean.TRUE.equals(a.getDoitChangerMotDePasse());
        return new SessionAdministrateur(jetons.creer(a.getId(), provisoire), EquipeService.profil(a));
    }

    @Transactional
    public void deconnecter(long id) {
        journal.tracer(id, "DECONNEXION", "ADMINISTRATEUR", id, null);
    }
}
