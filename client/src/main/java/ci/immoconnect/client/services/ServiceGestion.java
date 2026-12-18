package ci.immoconnect.client.services;

import ci.immoconnect.commun.dto.*;
import java.util.List;

public final class ServiceGestion {
    private ServiceGestion() { }

    public static List<BienResume> biens() { return ApiClient.getListe("/biens", BienResume.class); }
    public static BienDetail bien(long id) { return ApiClient.get("/biens/" + id, BienDetail.class); }
    public static BienDetail publier(BienSaisie s) { return ApiClient.post("/biens", s, BienDetail.class); }
    public static BienDetail retirer(long id) { return ApiClient.post("/biens/" + id + "/retrait", null, BienDetail.class); }
    public static BienDetail republier(long id) { return ApiClient.post("/biens/" + id + "/publication", null, BienDetail.class); }
    public static BienDetail ajouterLogement(long bien, LogementSaisie s) { return ApiClient.post("/biens/" + bien + "/logements", s, BienDetail.class); }
    public static BienDetail modifierLogement(long logement, LogementSaisie s) { return ApiClient.put("/biens/logements/" + logement, s, BienDetail.class); }
    public static BienDetail ajouterPhoto(long bien, String base64) { return ApiClient.post("/biens/" + bien + "/photos", new TexteDemande(base64), BienDetail.class); }
    public static BienDetail supprimerPhoto(long photo) { return ApiClient.deleteObjet("/biens/photos/" + photo, BienDetail.class); }
    public static List<LogementDto> logements() { return ApiClient.getListe("/biens/logements", LogementDto.class); }

    public static List<CodeInvitationDto> codes() { return ApiClient.getListe("/invitations", CodeInvitationDto.class); }
    public static CodeInvitationDto inviter(long logement, String destinataire) { return ApiClient.post("/invitations", new InvitationDemande(logement, destinataire), CodeInvitationDto.class); }
    public static CodeInvitationDto annulerCode(long id) { return ApiClient.post("/invitations/" + id + "/annulation", null, CodeInvitationDto.class); }
    public static CodeInvitationDto confirmerLocataire(long id) { return ApiClient.post("/invitations/" + id + "/confirmation", null, CodeInvitationDto.class); }
    public static CodeInvitationDto refuserLocataire(long id) { return ApiClient.post("/invitations/" + id + "/refus", null, CodeInvitationDto.class); }
    public static List<LocataireDto> locataires() { return ApiClient.getListe("/invitations/locataires", LocataireDto.class); }
    public static CodeInvitationDto rejoindre(String code) { return ApiClient.post("/invitations/rejoindre", new TexteDemande(code), CodeInvitationDto.class); }
    public static List<LogementLocataireDto> mesLogements() { return ApiClient.getListe("/invitations/mes-logements", LogementLocataireDto.class); }

    public static List<ContratDto> contrats() { return ApiClient.getListe("/contrats", ContratDto.class); }
    public static ContratDto contrat(long id) { return ApiClient.get("/contrats/" + id, ContratDto.class); }
    public static FichierDto contratPdf(long id) { return ApiClient.get("/contrats/" + id + "/pdf", FichierDto.class); }
    public static ContratDto etablirContrat(ContratSaisie s) { return ApiClient.post("/contrats", s, ContratDto.class); }
    public static ContratDto accepterContrat(long id) { return ApiClient.post("/contrats/" + id + "/acceptation", null, ContratDto.class); }
    public static ContratDto refuserContrat(long id) { return ApiClient.post("/contrats/" + id + "/refus", null, ContratDto.class); }
    public static ContratDto resilierContrat(long id) { return ApiClient.post("/contrats/" + id + "/resiliation", null, ContratDto.class); }

    public static List<EcheanceDto> echeances(Long contrat) { return ApiClient.getListe("/echeances" + (contrat == null ? "" : "?contrat=" + contrat), EcheanceDto.class); }
    public static PaiementDto payer(PaiementDemande d) { return ApiClient.post("/paiements", d, PaiementDto.class); }
    public static List<PaiementDto> paiements() { return ApiClient.getListe("/paiements", PaiementDto.class); }
    public static PaiementDto paiement(long id) { return ApiClient.get("/paiements/" + id, PaiementDto.class); }
    public static List<RecuDto> recus() { return ApiClient.getListe("/recus", RecuDto.class); }
    public static FichierDto recuPdf(long id) { return ApiClient.get("/recus/" + id + "/pdf", FichierDto.class); }
    public static CompteReceptionDto compteReception() { return ApiClient.get("/compte-reception", CompteReceptionDto.class); }
    public static CompteReceptionDto enregistrerCompte(CompteReceptionDto c) { return ApiClient.put("/compte-reception", c, CompteReceptionDto.class); }
    public static List<PlanDto> plans() { return ApiClient.getListe("/plans", PlanDto.class); }
    public static AbonnementDto abonnement() { return ApiClient.get("/abonnement", AbonnementDto.class); }
    public static AbonnementDto souscrire(SouscriptionDemande d) { return ApiClient.post("/abonnement", d, AbonnementDto.class); }

    public static List<ConversationDto> conversations() { return ApiClient.getListe("/conversations", ConversationDto.class); }
    public static List<MessageDto> messages(long conversation) { return ApiClient.getListe("/conversations/" + conversation + "/messages", MessageDto.class); }
    public static List<MessageDto> envoyer(long conversation, String texte) { return ApiClient.postListe("/conversations/" + conversation + "/messages", new TexteDemande(texte), MessageDto.class); }
    public static List<ReclamationDto> reclamations() { return ApiClient.getListe("/reclamations", ReclamationDto.class); }
    public static ReclamationDto reclamation(long id) { return ApiClient.get("/reclamations/" + id, ReclamationDto.class); }
    public static ReclamationDto creerReclamation(ReclamationSaisie s) { return ApiClient.post("/reclamations", s, ReclamationDto.class); }
    public static ReclamationDto statutReclamation(long id, String statut, String texte) { return ApiClient.put("/reclamations/" + id + "/statut", new StatutDemandeChangement(statut, texte), ReclamationDto.class); }
    public static List<LitigeDto> litiges() { return ApiClient.getListe("/litiges", LitigeDto.class); }
    public static LitigeDto litige(long id) { return ApiClient.get("/litiges/" + id, LitigeDto.class); }
    public static LitigeDto ouvrirLitige(LitigeSaisie s) { return ApiClient.post("/litiges", s, LitigeDto.class); }
    public static LitigeDto messageLitige(long id, String texte) { return ApiClient.post("/litiges/" + id + "/messages", new TexteDemande(texte), LitigeDto.class); }
    public static List<DemandeScDto> demandes() { return ApiClient.getListe("/service-client", DemandeScDto.class); }
    public static DemandeScDto demande(long id) { return ApiClient.get("/service-client/" + id, DemandeScDto.class); }
    public static DemandeScDto creerDemande(String sujet, String message) { return ApiClient.post("/service-client", new DemandeScSaisie(sujet, message), DemandeScDto.class); }
    public static DemandeScDto messageDemande(long id, String texte) { return ApiClient.post("/service-client/" + id + "/messages", new TexteDemande(texte), DemandeScDto.class); }
    public static List<PieceDto> pieces() { return ApiClient.getListe("/pieces", PieceDto.class); }
    public static PieceDto deposerPiece(PieceSaisie s) { return ApiClient.post("/pieces", s, PieceDto.class); }
    public static void supprimerCompte(String motDePasse) { ApiClient.post("/moi/suppression", new MotDePasseDemande(motDePasse)); }
    public static void toutMarquerLu() { ApiClient.put("/moi/notifications/lues", null); }
}
