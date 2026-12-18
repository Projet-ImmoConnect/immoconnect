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

@Path("/recus")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class RecuRessource {
    @Inject PaiementService service;
    @Inject UtilisateurConnecte moi;

    @GET public List<RecuDto> recus() { return service.recus(moi.id(), moi.role()); }
    @GET @Path("{id}/pdf") public FichierDto recuPdf(@PathParam("id") long id) { return service.recuPdf(moi.id(), id); }
}
