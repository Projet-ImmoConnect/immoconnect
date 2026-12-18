package ci.immoconnect.backendadmin.erreurs;

import ci.immoconnect.commun.erreurs.CodeErreur;
import ci.immoconnect.commun.erreurs.ErreurApi;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class TraducteurErreursInattendues implements ExceptionMapper<Exception> {
    private static final Logger LOG = Logger.getLogger(TraducteurErreursInattendues.class.getName());

    @Override
    public Response toResponse(Exception e) {
        if (e instanceof ExceptionMetier m) return new TraducteurErreurs().toResponse(m);
        if (e instanceof WebApplicationException w) return w.getResponse();
        LOG.log(Level.SEVERE, "Erreur inattendue", e);
        return Response.status(500).type(MediaType.APPLICATION_JSON)
                .entity(ErreurApi.de(CodeErreur.ERREUR_SERVEUR, null)).build();
    }
}
