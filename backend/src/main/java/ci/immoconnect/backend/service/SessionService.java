package ci.immoconnect.backend.service;

import ci.immoconnect.backend.depot.UtilisateurRepository;
import ci.immoconnect.backend.entite.Utilisateur;
import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.backend.securite.Hachage;
import ci.immoconnect.backend.securite.ServiceJeton;
import ci.immoconnect.commun.dto.ConnexionDemande;
import ci.immoconnect.commun.dto.SessionOuverte;
import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.enums.StatutCompte;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;

@ApplicationScoped
public class SessionService {
    @Inject UtilisateurRepository utilisateurs;
    @Inject Hachage hachage;
    @Inject ServiceJeton jetons;
    @Inject JournalService journal;
    @Inject ParametresService parametres;

    private String factice;
    private String hacheFactice() {
        if (factice == null) factice = hachage.hacher("compte-inexistant");
        return factice;
    }

    @Transactional(dontRollbackOn = ExceptionMetier.class)
    public SessionOuverte connecter(ConnexionDemande d) {
        if (d.espace() != null && !"CLIENT".equals(d.espace())) throw new ExceptionMetier(CodeErreur.ESPACE_INTERDIT);
        String tel = d.telephone() == null ? "" : d.telephone().replaceAll("\\s", "");
        Utilisateur u = utilisateurs.parTelephone(tel).orElse(null);
        if (u == null) {
            hachage.verifier("x", hacheFactice());
            throw new ExceptionMetier(CodeErreur.IDENTIFIANTS_INCORRECTS);
        }
        OffsetDateTime maintenant = OffsetDateTime.now();
        if (u.getVerrouilleJusquA() != null && u.getVerrouilleJusquA().isAfter(maintenant))
            throw new ExceptionMetier(CodeErreur.COMPTE_VERROUILLE);
        if (!hachage.verifier(d.motDePasse(), u.getMotDePasseHache())) {
            int echecs = u.getTentativesEchouees() + 1;
            u.setTentativesEchouees(echecs);
            if (echecs >= parametres.entier("connexion_tentatives_max", 5)) {
                u.setVerrouilleJusquA(maintenant.plusMinutes(parametres.entier("connexion_verrouillage_minutes", 15)));
                u.setTentativesEchouees(0);
                journal.tracer(u.getId(), u.getRole().name(), "CONNEXION_BLOQUEE", "UTILISATEUR", u.getId(), null);
                throw new ExceptionMetier(CodeErreur.COMPTE_VERROUILLE);
            }
            journal.tracer(u.getId(), u.getRole().name(), "CONNEXION_ECHOUEE", "UTILISATEUR", u.getId(), null);
            throw new ExceptionMetier(CodeErreur.IDENTIFIANTS_INCORRECTS);
        }
        if (u.getStatut() == StatutCompte.SUSPENDU || u.getStatut() == StatutCompte.SUPPRIME) throw new ExceptionMetier(CodeErreur.COMPTE_SUSPENDU);
        if (u.getStatut() == StatutCompte.CREE) throw new ExceptionMetier(CodeErreur.CODE_EXPIRE, "code");
        u.setTentativesEchouees(0);
        u.setVerrouilleJusquA(null);
        u.setDerniereConnexion(maintenant);
        journal.tracer(u.getId(), u.getRole().name(), "CONNEXION", "UTILISATEUR", u.getId(), null);
        return new SessionOuverte(jetons.creer(u.getId(), u.getRole()), MoiService.profil(u));
    }

    @Transactional
    public void deconnecter(long id, Role role) {
        journal.tracer(id, role.name(), "DECONNEXION", "UTILISATEUR", id, null);
    }
}
