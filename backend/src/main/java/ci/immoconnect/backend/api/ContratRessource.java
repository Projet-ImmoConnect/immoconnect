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

@Path("/contrats")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class ContratRessource {
    @Inject ContratService service;
    @Inject UtilisateurConnecte moi;

    @GET public List<ContratDto> lister() { return service.lister(moi.id(), moi.role()); }
    @GET @Path("{id}") public ContratDto detail(@PathParam("id") long id) { return service.detail(moi.id(), id); }
    @GET @Path("{id}/pdf") public FichierDto pdf(@PathParam("id") long id) { return service.pdf(moi.id(), id); }
    @POST @RolesRequis(Role.PROPRIETAIRE) public ContratDto etablir(ContratSaisie s) { return service.etablir(moi.id(), s); }
    @POST @Path("{id}/acceptation") @RolesRequis(Role.LOCATAIRE) public ContratDto accepter(@PathParam("id") long id) { return service.accepter(moi.id(), id); }
    @POST @Path("{id}/refus") @RolesRequis(Role.LOCATAIRE) public ContratDto refuser(@PathParam("id") long id) { return service.refuser(moi.id(), id); }
    @POST @Path("{id}/resiliation") @RolesRequis(Role.PROPRIETAIRE) public ContratDto resilier(@PathParam("id") long id) { return service.resilier(moi.id(), id); }
}
