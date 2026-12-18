package ci.immoconnect.backendadmin.api;

import ci.immoconnect.backendadmin.securite.AdministrateurConnecte;
import ci.immoconnect.backendadmin.service.EquipeService;
import ci.immoconnect.commun.dto.MembreEquipe;
import ci.immoconnect.commun.dto.MotDePasseProvisoire;
import ci.immoconnect.commun.dto.NouvelAdministrateur;
import ci.immoconnect.commun.enums.StatutAdministrateur;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/admin/administrateurs")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EquipeRessource {
    @Inject EquipeService service;
    @Inject AdministrateurConnecte moi;

    @GET
    public List<MembreEquipe> lister() { return service.lister(moi.id()); }

    @POST
    public Response creer(NouvelAdministrateur d) {
        return Response.status(Response.Status.CREATED).entity(service.creer(moi.id(), d)).build();
    }

    @POST @Path("{id}/suspension")
    public Response suspendre(@PathParam("id") long id) { service.changerStatut(moi.id(), id, StatutAdministrateur.SUSPENDU); return Response.noContent().build(); }

    @POST @Path("{id}/reactivation")
    public Response reactiver(@PathParam("id") long id) { service.changerStatut(moi.id(), id, StatutAdministrateur.ACTIF); return Response.noContent().build(); }

    @POST @Path("{id}/mot-de-passe-provisoire")
    public MotDePasseProvisoire provisoire(@PathParam("id") long id) { return service.nouveauProvisoire(moi.id(), id); }
}
