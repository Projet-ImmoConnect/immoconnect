package ci.immoconnect.backend.securite;

import ci.immoconnect.backend.depot.UtilisateurRepository;
import ci.immoconnect.backend.entite.Utilisateur;
import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.enums.StatutCompte;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import java.lang.reflect.Method;
import java.util.Arrays;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class FiltreJeton implements ContainerRequestFilter {
    @Context ResourceInfo ressource;
    @Inject ServiceJeton jetons;
    @Inject UtilisateurConnecte utilisateur;
    @Inject UtilisateurRepository utilisateurs;

    @Override
    public void filter(ContainerRequestContext demande) {
        Method m = ressource.getResourceMethod();
        Class<?> c = ressource.getResourceClass();
        if (m == null) return;
        boolean public_ = m.isAnnotationPresent(Public.class) || (c != null && c.isAnnotationPresent(Public.class));
        String entete = demande.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (entete != null && entete.startsWith("Bearer ")) {
            try {
                ServiceJeton.Identite id = jetons.lire(entete.substring(7).trim());
                Utilisateur u = utilisateurs.parId(id.id()).orElseThrow(() -> new ExceptionMetier(CodeErreur.NON_CONNECTE));
                if (u.getStatut() == StatutCompte.SUSPENDU || u.getStatut() == StatutCompte.SUPPRIME)
                    throw new ExceptionMetier(CodeErreur.COMPTE_SUSPENDU);
                utilisateur.definir(id.id(), id.role());
            } catch (ExceptionMetier e) {
                if (!public_) throw e;
            }
        } else if (!public_) {
            throw new ExceptionMetier(CodeErreur.NON_CONNECTE);
        }
        if (public_) return;
        RolesRequis r = m.isAnnotationPresent(RolesRequis.class) ? m.getAnnotation(RolesRequis.class)
                : (c != null ? c.getAnnotation(RolesRequis.class) : null);
        if (r != null && r.value().length > 0) {
            Role role = utilisateur.role();
            if (Arrays.stream(r.value()).noneMatch(x -> x == role)) throw new ExceptionMetier(CodeErreur.ACCES_REFUSE);
        }
    }
}
