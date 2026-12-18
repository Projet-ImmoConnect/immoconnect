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

@Path("/echeances")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class EcheanceRessource {
    @Inject PaiementService service;
    @Inject UtilisateurConnecte moi;

    @GET public List<EcheanceDto> echeances(@QueryParam("contrat") Long contrat) { return service.echeances(moi.id(), moi.role(), contrat); }
}
