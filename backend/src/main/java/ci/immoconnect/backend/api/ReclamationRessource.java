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

@Path("/reclamations")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class ReclamationRessource {
    @Inject EchangeService service;
    @Inject UtilisateurConnecte moi;

    @GET public List<ReclamationDto> reclamations() { return service.reclamations(moi.id(), moi.role()); }
    @GET @Path("{id}") public ReclamationDto reclamation(@PathParam("id") long id) { return service.reclamation(moi.id(), id, true); }
    @POST @RolesRequis(Role.LOCATAIRE) public ReclamationDto creer(ReclamationSaisie s) { return service.creerReclamation(moi.id(), s); }
    @PUT @Path("{id}/statut") public ReclamationDto statut(@PathParam("id") long id, StatutDemandeChangement d) { return service.changerStatut(moi.id(), moi.role(), id, d); }
}
