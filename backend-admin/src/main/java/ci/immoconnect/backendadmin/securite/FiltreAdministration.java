package ci.immoconnect.backendadmin.securite;

import ci.immoconnect.backendadmin.entite.Administrateur;
import ci.immoconnect.backendadmin.erreurs.ExceptionMetier;
import ci.immoconnect.commun.enums.StatutAdministrateur;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class FiltreAdministration implements ContainerRequestFilter {
    @Context ResourceInfo ressource;
    @Context HttpServletRequest requete;
    @Inject ServiceJetonAdmin jetons;
    @Inject AdministrateurConnecte administrateur;
    @PersistenceContext(unitName = "immoconnect-admin") EntityManager em;

    @Override
    public void filter(ContainerRequestContext demande) {
        if (!depuisCetOrdinateur()) throw new ExceptionMetier(CodeErreur.ACCES_REFUSE);
        Method m = ressource.getResourceMethod();
        Class<?> c = ressource.getResourceClass();
        if (m == null) return;
        if (marque(m, c, Public.class)) return;
        String entete = demande.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (entete == null || !entete.startsWith("Bearer ")) throw new ExceptionMetier(CodeErreur.NON_CONNECTE);
        ServiceJetonAdmin.Identite id = jetons.lire(entete.substring(7).trim());
        if (id.provisoire() && !marque(m, c, AutoriseAvecMotDePasseProvisoire.class))
            throw new ExceptionMetier(CodeErreur.MOT_DE_PASSE_PROVISOIRE);
        Administrateur a = em.find(Administrateur.class, id.id());
        if (a == null) throw new ExceptionMetier(CodeErreur.NON_CONNECTE);
        if (a.getStatut() == StatutAdministrateur.SUSPENDU) throw new ExceptionMetier(CodeErreur.COMPTE_SUSPENDU);
        administrateur.definir(id.id());
    }

    private static boolean marque(Method m, Class<?> c, Class<? extends Annotation> a) {
        return m.isAnnotationPresent(a) || (c != null && c.isAnnotationPresent(a));
    }

    private static final String[] ENTETES_RELAIS = {
            "X-Forwarded-For", "X-Forwarded-Host", "X-Forwarded-Proto", "Forwarded", "X-Real-IP", "CF-Connecting-IP", "CF-Ray", "True-Client-IP"};

    private boolean depuisCetOrdinateur() {
        if (requete == null) return false;
        for (String entete : ENTETES_RELAIS) {
            if (requete.getHeader(entete) != null) return false;
        }
        try {
            return InetAddress.getByName(requete.getRemoteAddr()).isLoopbackAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }
}
