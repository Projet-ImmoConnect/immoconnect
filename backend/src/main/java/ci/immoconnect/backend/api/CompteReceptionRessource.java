package ci.immoconnect.backend.api;

import ci.immoconnect.backend.securite.RolesRequis;
import ci.immoconnect.backend.securite.UtilisateurConnecte;
import ci.immoconnect.backend.service.*;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.Role;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/compte-reception")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class CompteReceptionRessource {
    @Inject PaiementService service;
    @Inject UtilisateurConnecte moi;

    @GET @RolesRequis(Role.PROPRIETAIRE)
    public Response compte() {
        CompteReceptionDto c = service.compteReception(moi.id());
        return c == null ? Response.noContent().build() : Response.ok(c).build();
    }
    @PUT @RolesRequis(Role.PROPRIETAIRE) public CompteReceptionDto enregistrerCompte(CompteReceptionDto d) { return service.enregistrerCompte(moi.id(), d); }
}
