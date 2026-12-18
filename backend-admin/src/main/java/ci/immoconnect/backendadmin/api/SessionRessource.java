package ci.immoconnect.backendadmin.api;

import ci.immoconnect.backendadmin.securite.AdministrateurConnecte;
import ci.immoconnect.backendadmin.securite.AutoriseAvecMotDePasseProvisoire;
import ci.immoconnect.backendadmin.securite.Public;
import ci.immoconnect.backendadmin.service.SessionAdminService;
import ci.immoconnect.commun.dto.ConnexionAdministrateur;
import ci.immoconnect.commun.dto.SessionAdministrateur;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/admin/sessions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SessionRessource {
    @Inject SessionAdminService service;
    @Inject AdministrateurConnecte moi;

    @POST @Public
    public SessionAdministrateur connecter(ConnexionAdministrateur d) { return service.connecter(d); }

    @DELETE @AutoriseAvecMotDePasseProvisoire
    public Response deconnecter() { service.deconnecter(moi.id()); return Response.noContent().build(); }
}
