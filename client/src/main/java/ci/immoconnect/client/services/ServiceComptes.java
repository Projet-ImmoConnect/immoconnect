package ci.immoconnect.client.services;

import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.Role;

public final class ServiceComptes {
    private ServiceComptes() { }

    public static Etat etat() { return ApiClient.get("/etat", Etat.class); }

    public static CompteCree inscrire(String telephone, String email, String nom, String prenom, Role role, String motDePasse) {
        return ApiClient.post("/comptes", new InscriptionDemande(telephone, email, nom, prenom, role, motDePasse), CompteCree.class);
    }

    public static SessionOuverte verifier(String telephone, String code) {
        SessionOuverte s = ApiClient.post("/comptes/verification", new VerificationDemande(telephone, code), SessionOuverte.class);
        Session.ouvrir(s);
        return s;
    }

    public static CodeSimule renvoyerCode(String telephone) {
        return ApiClient.post("/comptes/verification/renvoi", new TelephoneDemande(telephone), CodeSimule.class);
    }

    public static SessionOuverte connecter(String telephone, String motDePasse, String espace) {
        SessionOuverte s = ApiClient.post("/sessions", new ConnexionDemande(telephone, motDePasse, espace), SessionOuverte.class);
        Session.ouvrir(s);
        return s;
    }

    public static void deconnecter() {
        try { if (Session.ouverte()) ApiClient.delete("/sessions"); } finally { Session.fermer(); }
    }

    public static CodeSimule motDePasseOublie(String telephone) {
        return ApiClient.post("/mot-de-passe/oubli", new TelephoneDemande(telephone), CodeSimule.class);
    }

    public static void nouveauMotDePasse(String telephone, String code, String nouveau) {
        ApiClient.post("/mot-de-passe/nouveau", new NouveauMotDePasse(telephone, code, nouveau));
    }
}
