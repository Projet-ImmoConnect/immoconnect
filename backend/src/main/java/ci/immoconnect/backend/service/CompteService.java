package ci.immoconnect.backend.service;

import ci.immoconnect.backend.depot.CodeOtpRepository;
import ci.immoconnect.backend.depot.UtilisateurRepository;
import ci.immoconnect.backend.entite.CodeOtp;
import ci.immoconnect.backend.entite.Preferences;
import ci.immoconnect.backend.entite.Utilisateur;
import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.backend.securite.Hachage;
import ci.immoconnect.backend.securite.ServiceJeton;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.ObjectifOtp;
import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.enums.StatutCompte;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.security.SecureRandom;
import java.time.OffsetDateTime;

@ApplicationScoped
public class CompteService {
    private static final SecureRandom HASARD = new SecureRandom();

    @PersistenceContext EntityManager em;
    @Inject UtilisateurRepository utilisateurs;
    @Inject CodeOtpRepository codes;
    @Inject Hachage hachage;
    @Inject ServiceJeton jetons;
    @Inject JournalService journal;
    @Inject ParametresService parametres;

    @Transactional
    public CompteCree inscrire(InscriptionDemande d) {
        if (d.role() != Role.PROPRIETAIRE && d.role() != Role.LOCATAIRE) throw new ExceptionMetier(CodeErreur.ROLE_INTERDIT, "role");
        String tel = Validation.telephone(d.telephone());
        String email = Validation.emailFacultatif(d.email());
        String nom = Validation.texte(d.nom(), "nom", 80);
        String prenom = Validation.texte(d.prenom(), "prenom", 80);
        Validation.motDePasse(d.motDePasse(), "motDePasse");
        if (utilisateurs.parTelephone(tel).isPresent()) throw new ExceptionMetier(CodeErreur.TELEPHONE_DEJA_UTILISE, "telephone");
        if (email != null && utilisateurs.emailUtilise(email)) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "email");

        Utilisateur u = new Utilisateur();
        u.setTelephone(tel); u.setEmail(email); u.setNom(nom); u.setPrenom(prenom); u.setRole(d.role());
        u.setStatut(StatutCompte.CREE);
        u.setMotDePasseHache(hachage.hacher(d.motDePasse()));
        utilisateurs.enregistrer(u);
        Preferences p = new Preferences();
        p.setUtilisateur(u);
        em.persist(p);
        String code = nouveauCode(u, ObjectifOtp.INSCRIPTION);
        journal.tracer(u.getId(), u.getRole().name(), "INSCRIPTION", "UTILISATEUR", u.getId(), null);
        return new CompteCree(u.getId(), code);
    }

    @Transactional(dontRollbackOn = ExceptionMetier.class)
    public SessionOuverte verifier(VerificationDemande d) {
        Utilisateur u = utilisateurs.parTelephone(Validation.telephone(d.telephone()))
                .orElseThrow(() -> new ExceptionMetier(CodeErreur.CODE_INCORRECT, "code"));
        verifierCode(u, ObjectifOtp.INSCRIPTION, d.code());
        if (u.getStatut() == StatutCompte.CREE) u.setStatut(StatutCompte.ACTIF);
        u.setDerniereConnexion(OffsetDateTime.now());
        journal.tracer(u.getId(), u.getRole().name(), "COMPTE_VERIFIE", "UTILISATEUR", u.getId(), null);
        return new SessionOuverte(jetons.creer(u.getId(), u.getRole()), MoiService.profil(u));
    }

    @Transactional
    public CodeSimule renvoyerCode(TelephoneDemande d, ObjectifOtp objectif) {
        Utilisateur u = utilisateurs.parTelephone(Validation.telephone(d.telephone())).orElse(null);
        if (u == null) {
            return new CodeSimule(String.format("%06d", HASARD.nextInt(1_000_000)));
        }
        codes.plusRecent(u.getId(), objectif).ifPresent(c -> {
            if (c.getCreeLe().isAfter(OffsetDateTime.now().minusMinutes(1))) throw new ExceptionMetier(CodeErreur.TROP_TOT);
        });
        codes.dernier(u.getId(), objectif).ifPresent(c -> c.setUtilise(Boolean.TRUE));
        return new CodeSimule(nouveauCode(u, objectif));
    }

    @Transactional(dontRollbackOn = ExceptionMetier.class)
    public void nouveauMotDePasse(NouveauMotDePasse d) {
        Utilisateur u = utilisateurs.parTelephone(Validation.telephone(d.telephone()))
                .orElseThrow(() -> new ExceptionMetier(CodeErreur.CODE_INCORRECT, "code"));
        Validation.motDePasse(d.nouveauMotDePasse(), "nouveauMotDePasse");
        verifierCode(u, ObjectifOtp.MOT_DE_PASSE, d.code());
        u.setMotDePasseHache(hachage.hacher(d.nouveauMotDePasse()));
        u.setTentativesEchouees(0);
        u.setVerrouilleJusquA(null);
        journal.tracer(u.getId(), u.getRole().name(), "MOT_DE_PASSE_REINITIALISE", "UTILISATEUR", u.getId(), null);
    }

    private String nouveauCode(Utilisateur u, ObjectifOtp objectif) {
        String code = String.format("%06d", HASARD.nextInt(1_000_000));
        CodeOtp c = new CodeOtp();
        c.setUtilisateur(u);
        c.setObjectif(objectif);
        c.setCodeHache(hachage.hacher(code));
        c.setCreeLe(OffsetDateTime.now());
        c.setExpireLe(OffsetDateTime.now().plusMinutes(parametres.entier("code_otp_validite_minutes", 5)));
        codes.enregistrer(c);
        return code;
    }

    private void verifierCode(Utilisateur u, ObjectifOtp objectif, String saisi) {
        CodeOtp c = codes.dernier(u.getId(), objectif).orElseThrow(() -> new ExceptionMetier(CodeErreur.CODE_EXPIRE, "code"));
        int max = parametres.entier("code_otp_essais_max", 3);
        if (c.getExpireLe().isBefore(OffsetDateTime.now())) throw new ExceptionMetier(CodeErreur.CODE_EXPIRE, "code");
        if (c.getEssais() >= max) throw new ExceptionMetier(CodeErreur.TROP_D_ESSAIS, "code");
        if (saisi == null || !hachage.verifier(saisi.trim(), c.getCodeHache())) {
            c.setEssais(c.getEssais() + 1);
            throw new ExceptionMetier(c.getEssais() >= max ? CodeErreur.TROP_D_ESSAIS : CodeErreur.CODE_INCORRECT, "code");
        }
        c.setUtilise(Boolean.TRUE);
    }
}
