package ci.immoconnect.backend.securite;

import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class UtilisateurConnecte {
    private Long id;
    private Role role;

    void definir(long id, Role role) { this.id = id; this.role = role; }

    public long id() {
        if (id == null) throw new ExceptionMetier(CodeErreur.NON_CONNECTE);
        return id;
    }
    public Role role() {
        if (role == null) throw new ExceptionMetier(CodeErreur.NON_CONNECTE);
        return role;
    }
}
