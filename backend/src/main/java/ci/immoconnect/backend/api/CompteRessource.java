package ci.immoconnect.backend.api;

import ci.immoconnect.backend.securite.Public;
import ci.immoconnect.backend.service.CompteService;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.ObjectifOtp;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CompteRessource {
    @Inject CompteService service;

    @POST @Path("comptes") @Public
    public Response inscrire(InscriptionDemande d) {
        return Response.status(Response.Status.CREATED).entity(service.inscrire(d)).build();
    }

    @POST @Path("comptes/verification") @Public
    public SessionOuverte verifier(VerificationDemande d) { return service.verifier(d); }

    @POST @Path("comptes/verification/renvoi") @Public
    public CodeSimule renvoyer(TelephoneDemande d) { return service.renvoyerCode(d, ObjectifOtp.INSCRIPTION); }

    @POST @Path("mot-de-passe/oubli") @Public
    public CodeSimule oubli(TelephoneDemande d) { return service.renvoyerCode(d, ObjectifOtp.MOT_DE_PASSE); }

    @POST @Path("mot-de-passe/nouveau") @Public
    public Response nouveau(NouveauMotDePasse d) { service.nouveauMotDePasse(d); return Response.noContent().build(); }
}
