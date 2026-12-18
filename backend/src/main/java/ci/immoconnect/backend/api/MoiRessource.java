package ci.immoconnect.backend.api;

import ci.immoconnect.backend.securite.RolesRequis;
import ci.immoconnect.backend.securite.UtilisateurConnecte;
import ci.immoconnect.backend.service.MoiService;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.Role;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/moi")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MoiRessource {
    @Inject MoiService service;
    @Inject UtilisateurConnecte moi;

    @GET
    public Profil lire() { return service.lire(moi.id()); }

    @PUT @RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
    public Profil modifier(ProfilModif m) { return service.modifier(moi.id(), m); }

    @PUT @Path("mot-de-passe")
    public Response motDePasse(ChangementMotDePasse c) { service.changerMotDePasse(moi.id(), c); return Response.noContent().build(); }

    @GET @Path("preferences") @RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
    public PreferencesDto preferences() { return service.preferences(moi.id()); }

    @PUT @Path("preferences") @RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
    public PreferencesDto modifierPreferences(PreferencesDto d) { return service.modifierPreferences(moi.id(), d); }

    @GET @Path("resume") @RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
    public Resume resume() { return service.resume(moi.id(), moi.role()); }

    @GET @Path("notifications")
    public List<NotificationDto> notifications(@QueryParam("nonLues") @DefaultValue("false") boolean nonLues,
                                               @QueryParam("page") @DefaultValue("0") int page,
                                               @QueryParam("taille") @DefaultValue("20") int taille) {
        return service.notifications(moi.id(), nonLues, page, Math.min(Math.max(taille, 1), 100));
    }

    @PUT @Path("notifications/{id}/lue")
    public Response lue(@PathParam("id") long id) { service.marquerLue(moi.id(), id); return Response.noContent().build(); }

    @PUT @Path("notifications/lues")
    public Response toutesLues() { service.toutMarquerLu(moi.id()); return Response.noContent().build(); }

    @POST @Path("suppression") @RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
    public Response supprimer(MotDePasseDemande d) { service.supprimer(moi.id(), d == null ? null : d.motDePasse()); return Response.noContent().build(); }
}
