package ci.immoconnect.backendadmin.api;

import ci.immoconnect.backendadmin.service.TableauService;
import ci.immoconnect.commun.dto.TableauDeBord;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/admin/tableau-de-bord")
@Produces(MediaType.APPLICATION_JSON)
public class TableauRessource {
    @Inject TableauService service;

    @GET
    public TableauDeBord tableau() { return service.tableau(); }
}
