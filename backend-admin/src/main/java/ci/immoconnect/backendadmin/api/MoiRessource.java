package ci.immoconnect.backendadmin.api;

import ci.immoconnect.backendadmin.securite.AdministrateurConnecte;
import ci.immoconnect.backendadmin.securite.AutoriseAvecMotDePasseProvisoire;
import ci.immoconnect.backendadmin.service.EquipeService;
import ci.immoconnect.commun.dto.ChangementMotDePasse;
import ci.immoconnect.commun.dto.ProfilAdministrateur;
import ci.immoconnect.commun.dto.SessionAdministrateur;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/admin/moi")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@AutoriseAvecMotDePasseProvisoire
public class MoiRessource {
    @Inject EquipeService service;
    @Inject AdministrateurConnecte moi;

    @GET
    public ProfilAdministrateur lire() { return service.moi(moi.id()); }

    @PUT @Path("mot-de-passe")
    public SessionAdministrateur motDePasse(ChangementMotDePasse c) { return service.changerMotDePasse(moi.id(), c); }
}
