package ci.immoconnect.backend.api;

import ci.immoconnect.backend.securite.RolesRequis;
import ci.immoconnect.backend.securite.UtilisateurConnecte;
import ci.immoconnect.backend.service.*;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.Role;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/invitations")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class InvitationRessource {
    @Inject InvitationService service;
    @Inject UtilisateurConnecte moi;

    @GET @RolesRequis(Role.PROPRIETAIRE) public List<CodeInvitationDto> lister() { return service.lister(moi.id()); }
    @POST @RolesRequis(Role.PROPRIETAIRE) public CodeInvitationDto creer(InvitationDemande d) { return service.creer(moi.id(), d); }
    @POST @Path("{id}/annulation") @RolesRequis(Role.PROPRIETAIRE) public CodeInvitationDto annuler(@PathParam("id") long id) { return service.annuler(moi.id(), id); }
    @POST @Path("{id}/confirmation") @RolesRequis(Role.PROPRIETAIRE) public CodeInvitationDto confirmer(@PathParam("id") long id) { return service.confirmer(moi.id(), id); }
    @POST @Path("{id}/refus") @RolesRequis(Role.PROPRIETAIRE) public CodeInvitationDto refuser(@PathParam("id") long id) { return service.refuser(moi.id(), id); }
    @GET @Path("locataires") @RolesRequis(Role.PROPRIETAIRE) public List<LocataireDto> locataires() { return service.locataires(moi.id()); }

    @POST @Path("rejoindre") @RolesRequis(Role.LOCATAIRE) public CodeInvitationDto rejoindre(TexteDemande t) { return service.rejoindre(moi.id(), t == null ? null : t.texte()); }
    @GET @Path("mes-logements") @RolesRequis(Role.LOCATAIRE) public List<LogementLocataireDto> mesLogements() { return service.logementsLocataire(moi.id()); }
}
