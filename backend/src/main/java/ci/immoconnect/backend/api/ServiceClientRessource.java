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

@Path("/service-client")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class ServiceClientRessource {
    @Inject EchangeService service;
    @Inject UtilisateurConnecte moi;

    @GET public List<DemandeScDto> demandes() { return service.demandes(moi.id()); }
    @GET @Path("{id}") public DemandeScDto demande(@PathParam("id") long id) { return service.demande(moi.id(), id); }
    @POST public DemandeScDto creerDemande(DemandeScSaisie s) { return service.creerDemande(moi.id(), moi.role(), s); }
    @POST @Path("{id}/messages") public DemandeScDto messageDemande(@PathParam("id") long id, TexteDemande t) { return service.messageDemande(moi.id(), id, t == null ? null : t.texte()); }
}
