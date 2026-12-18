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

@Path("/litiges")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class LitigeRessource {
    @Inject EchangeService service;
    @Inject UtilisateurConnecte moi;

    @GET public List<LitigeDto> litiges() { return service.litiges(moi.id()); }
    @GET @Path("{id}") public LitigeDto litige(@PathParam("id") long id) { return service.litige(moi.id(), id); }
    @POST public LitigeDto ouvrir(LitigeSaisie s) { return service.ouvrirLitige(moi.id(), moi.role(), s); }
    @POST @Path("{id}/messages") public LitigeDto messageLitige(@PathParam("id") long id, TexteDemande t) { return service.messageLitige(moi.id(), id, t == null ? null : t.texte()); }
}
