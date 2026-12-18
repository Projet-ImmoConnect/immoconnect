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

@Path("/conversations")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesRequis({Role.PROPRIETAIRE, Role.LOCATAIRE})
public class ConversationRessource {
    @Inject EchangeService service;
    @Inject UtilisateurConnecte moi;

    @GET public List<ConversationDto> conversations() { return service.conversations(moi.id()); }
    @GET @Path("{id}/messages") public List<MessageDto> messages(@PathParam("id") long id) { return service.messages(moi.id(), id); }
    @POST @Path("{id}/messages") public List<MessageDto> envoyer(@PathParam("id") long id, TexteDemande t) { return service.envoyer(moi.id(), id, t == null ? null : t.texte()); }
}
