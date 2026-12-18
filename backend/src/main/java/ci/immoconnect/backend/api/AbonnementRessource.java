package ci.immoconnect.backend.api;

import ci.immoconnect.backend.securite.RolesRequis;
import ci.immoconnect.backend.securite.UtilisateurConnecte;
import ci.immoconnect.backend.service.*;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.Role;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/abonnement")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class AbonnementRessource {
    @Inject PaiementService service;
    @Inject UtilisateurConnecte moi;

    @GET @RolesRequis(Role.PROPRIETAIRE) public AbonnementDto abonnement() { return service.abonnement(moi.id()); }
    @POST @RolesRequis(Role.PROPRIETAIRE) public AbonnementDto souscrire(SouscriptionDemande d) { return service.souscrire(moi.id(), d); }
}
