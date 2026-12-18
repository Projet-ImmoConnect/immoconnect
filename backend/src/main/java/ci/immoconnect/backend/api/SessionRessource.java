package ci.immoconnect.backend.api;

import ci.immoconnect.backend.securite.Public;
import ci.immoconnect.backend.securite.UtilisateurConnecte;
import ci.immoconnect.backend.service.SessionService;
import ci.immoconnect.commun.dto.ConnexionDemande;
import ci.immoconnect.commun.dto.SessionOuverte;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/sessions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SessionRessource {
    @Inject SessionService service;
    @Inject UtilisateurConnecte moi;

    @POST @Public
    public SessionOuverte connecter(ConnexionDemande d) { return service.connecter(d); }

    @DELETE
    public Response deconnecter() { service.deconnecter(moi.id(), moi.role()); return Response.noContent().build(); }
}
