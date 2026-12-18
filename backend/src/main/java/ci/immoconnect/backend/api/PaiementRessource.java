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

@Path("/paiements")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class PaiementRessource {
    @Inject PaiementService service;
    @Inject UtilisateurConnecte moi;

    @POST @RolesRequis(Role.LOCATAIRE) public PaiementDto payer(PaiementDemande d) { return service.payer(moi.id(), d); }
    @GET public List<PaiementDto> paiements() { return service.paiements(moi.id(), moi.role()); }
    @GET @Path("{id}") public PaiementDto paiement(@PathParam("id") long id) { return service.paiement(moi.id(), id); }
}
