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

@Path("/biens")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis(Role.PROPRIETAIRE)
public class BienRessource {
    @Inject BienService service;
    @Inject UtilisateurConnecte moi;

    @GET public List<BienResume> lister() { return service.lister(moi.id()); }
    @POST public BienDetail publier(BienSaisie s) { return service.publier(moi.id(), s); }
    @GET @Path("{id}") public BienDetail detail(@PathParam("id") long id) { return service.detail(moi.id(), id); }
    @POST @Path("{id}/retrait") public BienDetail retirer(@PathParam("id") long id) { return service.changerStatut(moi.id(), id, false); }
    @POST @Path("{id}/publication") public BienDetail republier(@PathParam("id") long id) { return service.changerStatut(moi.id(), id, true); }
    @POST @Path("{id}/logements") public BienDetail ajouterLogement(@PathParam("id") long id, LogementSaisie s) { return service.ajouterLogement(moi.id(), id, s); }
    @POST @Path("{id}/photos") public BienDetail ajouterPhoto(@PathParam("id") long id, TexteDemande t) { return service.ajouterPhoto(moi.id(), id, t == null ? null : t.texte()); }
    @DELETE @Path("photos/{photo}") public BienDetail supprimerPhoto(@PathParam("photo") long photo) { return service.supprimerPhoto(moi.id(), photo); }
    @GET @Path("logements") public List<LogementDto> logements() { return service.logements(moi.id()); }
    @PUT @Path("logements/{id}") public BienDetail modifierLogement(@PathParam("id") long id, LogementSaisie s) { return service.modifierLogement(moi.id(), id, s); }
}
