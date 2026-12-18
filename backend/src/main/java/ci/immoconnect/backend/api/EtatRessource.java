package ci.immoconnect.backend.api;

import ci.immoconnect.backend.securite.Public;
import ci.immoconnect.commun.dto.Etat;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/etat")
@Produces(MediaType.APPLICATION_JSON)
public class EtatRessource {
    @PersistenceContext EntityManager em;

    @GET
    @Public
    public Etat etat() {
        boolean base;
        try { em.createNativeQuery("select 1").getSingleResult(); base = true; } catch (RuntimeException e) { base = false; }
        return new Etat("1.0.0", base);
    }
}
