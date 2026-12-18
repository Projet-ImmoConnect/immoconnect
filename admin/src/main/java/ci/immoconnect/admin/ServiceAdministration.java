package ci.immoconnect.admin;

import ci.immoconnect.client.services.ApiClient;
import ci.immoconnect.client.services.Config;
import ci.immoconnect.client.services.Session;
import ci.immoconnect.commun.dto.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ServiceAdministration {
    public static final String ADRESSE = "http://localhost:8080/immoconnect-admin/api";

    private ServiceAdministration() { }

    public static void configurer() {
        String a = System.getProperty("immoconnect.adresse.admin");
        Config.utiliser(a == null || a.isBlank() ? ADRESSE : a);
    }

    public static Etat etat() { return ApiClient.get("/admin/etat", Etat.class); }

    public static ProfilAdministrateur connecter(String telephone, String motDePasse) {
        SessionAdministrateur s = ApiClient.post("/admin/sessions", new ConnexionAdministrateur(telephone, motDePasse), SessionAdministrateur.class);
        Session.ouvrirJeton(s.jeton());
        return s.profil();
    }

    public static void deconnecter() {
        try { if (Session.ouverte()) ApiClient.delete("/admin/sessions"); } finally { Session.fermer(); }
    }

    public static ProfilAdministrateur moi() { return ApiClient.get("/admin/moi", ProfilAdministrateur.class); }

    public static ProfilAdministrateur changerMotDePasse(String ancien, String nouveau) {
        SessionAdministrateur s = ApiClient.put("/admin/moi/mot-de-passe", new ChangementMotDePasse(ancien, nouveau), SessionAdministrateur.class);
        Session.ouvrirJeton(s.jeton());
        return s.profil();
    }

    public static TableauDeBord tableau() { return ApiClient.get("/admin/tableau-de-bord", TableauDeBord.class); }

    public static List<MembreEquipe> equipe() { return ApiClient.getListe("/admin/administrateurs", MembreEquipe.class); }

    public static MotDePasseProvisoire creerAdministrateur(String telephone, String nom, String prenom) {
        return ApiClient.post("/admin/administrateurs", new NouvelAdministrateur(telephone, nom, prenom), MotDePasseProvisoire.class);
    }

    public static void suspendre(long id) { ApiClient.post("/admin/administrateurs/" + id + "/suspension", null); }
    public static void reactiver(long id) { ApiClient.post("/admin/administrateurs/" + id + "/reactivation", null); }

    public static MotDePasseProvisoire nouveauProvisoire(long id) {
        return ApiClient.post("/admin/administrateurs/" + id + "/mot-de-passe-provisoire", null, MotDePasseProvisoire.class);
    }

    private static String q(String v) { return v == null ? "" : URLEncoder.encode(v, StandardCharsets.UTF_8); }
    public static List<UtilisateurAdminDto> utilisateurs(String role, String statut, String recherche) {
        return ApiClient.getListe("/admin/utilisateurs?role=" + q(role) + "&statut=" + q(statut) + "&recherche=" + q(recherche), UtilisateurAdminDto.class);
    }
    public static UtilisateurDetailAdmin utilisateur(long id) { return ApiClient.get("/admin/utilisateurs/" + id, UtilisateurDetailAdmin.class); }
    public static UtilisateurAdminDto suspendreUtilisateur(long id) { return ApiClient.post("/admin/utilisateurs/" + id + "/suspension", null, UtilisateurAdminDto.class); }
    public static UtilisateurAdminDto reactiverUtilisateur(long id) { return ApiClient.post("/admin/utilisateurs/" + id + "/reactivation", null, UtilisateurAdminDto.class); }
    public static UtilisateurAdminDto deverrouiller(long id) { return ApiClient.post("/admin/utilisateurs/" + id + "/deverrouillage", null, UtilisateurAdminDto.class); }
    public static List<PieceDto> pieces(boolean toutes) { return ApiClient.getListe("/admin/pieces?toutes=" + toutes, PieceDto.class); }
    public static PieceDto piece(long id) { return ApiClient.get("/admin/pieces/" + id, PieceDto.class); }
    public static FichierDto fichierPiece(long id) { return ApiClient.get("/admin/pieces/" + id + "/fichier", FichierDto.class); }
    public static PieceDto validerPiece(long id) { return ApiClient.post("/admin/pieces/" + id + "/validation", null, PieceDto.class); }
    public static PieceDto refuserPiece(long id, String motif) { return ApiClient.post("/admin/pieces/" + id + "/refus", new TexteDemande(motif), PieceDto.class); }
    public static List<LigneJournal> journal(String action, int page) { return ApiClient.getListe("/admin/journal?action=" + q(action) + "&page=" + page + "&taille=50", LigneJournal.class); }
    public static List<BienResume> biens() { return ApiClient.getListe("/admin/biens", BienResume.class); }
    public static List<ContratDto> contrats() { return ApiClient.getListe("/admin/contrats", ContratDto.class); }
    public static List<PaiementDto> paiements() { return ApiClient.getListe("/admin/paiements", PaiementDto.class); }
    public static List<AbonnementDto> abonnements() { return ApiClient.getListe("/admin/abonnements", AbonnementDto.class); }
    public static void suspendreAbonnement(long id) { ApiClient.post("/admin/abonnements/" + id + "/suspension", null); }
    public static void retablirAbonnement(long id) { ApiClient.post("/admin/abonnements/" + id + "/reactivation", null); }
    public static List<PlanDto> plans() { return ApiClient.getListe("/admin/plans", PlanDto.class); }
    public static List<PlanDto> enregistrerPlan(Long id, PlanSaisie s) {
        return id == null ? ApiClient.postListe("/admin/plans", s, PlanDto.class) : ApiClient.putListe("/admin/plans/" + id, s, PlanDto.class);
    }
    public static List<LitigeDto> litiges() { return ApiClient.getListe("/admin/litiges", LitigeDto.class); }
    public static LitigeDto litige(long id) { return ApiClient.get("/admin/litiges/" + id, LitigeDto.class); }
    public static LitigeDto deciderLitige(long id, LitigeDecision d) { return ApiClient.post("/admin/litiges/" + id + "/decision", d, LitigeDto.class); }
    public static LitigeDto messageLitige(long id, String texte) { return ApiClient.post("/admin/litiges/" + id + "/messages", new TexteDemande(texte), LitigeDto.class); }
    public static List<DemandeScDto> demandes() { return ApiClient.getListe("/admin/service-client", DemandeScDto.class); }
    public static DemandeScDto demande(long id) { return ApiClient.get("/admin/service-client/" + id, DemandeScDto.class); }
    public static DemandeScDto repondre(long id, String texte) { return ApiClient.post("/admin/service-client/" + id + "/messages", new TexteDemande(texte), DemandeScDto.class); }
    public static DemandeScDto clore(long id) { return ApiClient.post("/admin/service-client/" + id + "/cloture", null, DemandeScDto.class); }
    public static SecuriteDto securite() { return ApiClient.get("/admin/securite", SecuriteDto.class); }
    public static List<ParametreDto> parametres() { return ApiClient.getListe("/admin/parametres", ParametreDto.class); }
    public static List<ParametreDto> modifierParametre(String cle, String valeur) { return ApiClient.putListe("/admin/parametres/" + q(cle), new TexteDemande(valeur), ParametreDto.class); }
}
