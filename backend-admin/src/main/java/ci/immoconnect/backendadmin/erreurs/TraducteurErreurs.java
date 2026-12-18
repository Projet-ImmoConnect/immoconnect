package ci.immoconnect.backendadmin.erreurs;

import ci.immoconnect.commun.erreurs.ErreurApi;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class TraducteurErreurs implements ExceptionMapper<ExceptionMetier> {
    @Override
    public Response toResponse(ExceptionMetier e) {
        return Response.status(e.code().statutHttp())
                .type(MediaType.APPLICATION_JSON)
                .entity(ErreurApi.de(e.code(), e.champ()))
                .build();
    }
}
