package ci.immoconnect.backendadmin.api;

import ci.immoconnect.backendadmin.securite.AdministrateurConnecte;
import ci.immoconnect.backendadmin.service.GestionService;
import ci.immoconnect.commun.dto.*;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/admin")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class GestionRessource {
    @Inject GestionService service;
    @Inject AdministrateurConnecte moi;

    @GET @Path("utilisateurs")
    public List<UtilisateurAdminDto> utilisateurs(@QueryParam("role") String role, @QueryParam("statut") String statut, @QueryParam("recherche") String recherche) {
        return service.utilisateurs(role, statut, recherche);
    }
    @GET @Path("utilisateurs/{id}") public UtilisateurDetailAdmin utilisateur(@PathParam("id") long id) { return service.detailUtilisateur(id); }
    @POST @Path("utilisateurs/{id}/suspension") public UtilisateurAdminDto suspendre(@PathParam("id") long id) { return service.changerStatutUtilisateur(moi.id(), id, true); }
    @POST @Path("utilisateurs/{id}/reactivation") public UtilisateurAdminDto reactiver(@PathParam("id") long id) { return service.changerStatutUtilisateur(moi.id(), id, false); }
    @POST @Path("utilisateurs/{id}/deverrouillage") public UtilisateurAdminDto deverrouiller(@PathParam("id") long id) { return service.deverrouiller(moi.id(), id); }

    @GET @Path("pieces") public List<PieceDto> pieces(@QueryParam("toutes") @DefaultValue("false") boolean toutes) { return service.pieces(!toutes); }
    @GET @Path("pieces/{id}") public PieceDto piece(@PathParam("id") long id) { return service.piece(id); }
    @GET @Path("pieces/{id}/fichier") public FichierDto fichier(@PathParam("id") long id) { return service.fichierPiece(id); }
    @POST @Path("pieces/{id}/validation") public PieceDto valider(@PathParam("id") long id) { return service.deciderPiece(moi.id(), id, true, null); }
    @POST @Path("pieces/{id}/refus") public PieceDto refuser(@PathParam("id") long id, TexteDemande t) { return service.deciderPiece(moi.id(), id, false, t == null ? null : t.texte()); }

    @GET @Path("journal")
    public List<LigneJournal> journal(@QueryParam("action") String action, @QueryParam("page") @DefaultValue("0") int page,
                                      @QueryParam("taille") @DefaultValue("50") int taille) {
        return service.journal(action, page, Math.min(Math.max(taille, 1), 200));
    }

    @GET @Path("biens") public List<BienResume> biens() { return service.biens(); }
    @GET @Path("contrats") public List<ContratDto> contrats() { return service.contrats(); }
    @GET @Path("paiements") public List<PaiementDto> paiements() { return service.paiements(); }

    @GET @Path("abonnements") public List<AbonnementDto> abonnements() { return service.abonnements(); }
    @POST @Path("abonnements/{id}/suspension") public Response suspendreAbonnement(@PathParam("id") long id) { service.changerStatutAbonnement(moi.id(), id, true); return Response.noContent().build(); }
    @POST @Path("abonnements/{id}/reactivation") public Response retablirAbonnement(@PathParam("id") long id) { service.changerStatutAbonnement(moi.id(), id, false); return Response.noContent().build(); }
    @GET @Path("plans") public List<PlanDto> plans() { return service.plans(); }
    @POST @Path("plans") public List<PlanDto> creerPlan(PlanSaisie s) { return service.enregistrerPlan(moi.id(), null, s); }
    @PUT @Path("plans/{id}") public List<PlanDto> modifierPlan(@PathParam("id") long id, PlanSaisie s) { return service.enregistrerPlan(moi.id(), id, s); }

    @GET @Path("litiges") public List<LitigeDto> litiges() { return service.litiges(); }
    @GET @Path("litiges/{id}") public LitigeDto litige(@PathParam("id") long id) { return service.litige(id); }
    @POST @Path("litiges/{id}/decision") public LitigeDto decider(@PathParam("id") long id, LitigeDecision d) { return service.deciderLitige(moi.id(), id, d); }
    @POST @Path("litiges/{id}/messages") public LitigeDto message(@PathParam("id") long id, TexteDemande t) { return service.messageLitige(moi.id(), id, t == null ? null : t.texte()); }

    @GET @Path("service-client") public List<DemandeScDto> demandes() { return service.demandes(); }
    @GET @Path("service-client/{id}") public DemandeScDto demande(@PathParam("id") long id) { return service.demande(id); }
    @POST @Path("service-client/{id}/messages") public DemandeScDto repondre(@PathParam("id") long id, TexteDemande t) { return service.repondre(moi.id(), id, t == null ? null : t.texte()); }
    @POST @Path("service-client/{id}/cloture") public DemandeScDto clore(@PathParam("id") long id) { return service.clore(moi.id(), id); }

    @GET @Path("securite") public SecuriteDto securite() { return service.securite(); }
    @GET @Path("parametres") public List<ParametreDto> parametres() { return service.parametres(); }
    @PUT @Path("parametres/{cle}") public List<ParametreDto> modifierParametre(@PathParam("cle") String cle, TexteDemande t) { return service.modifierParametre(moi.id(), cle, t == null ? null : t.texte()); }
}
