package ci.immoconnect.backendadmin.securite;

import ci.immoconnect.backendadmin.erreurs.ExceptionMetier;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class AdministrateurConnecte {
    private Long id;

    void definir(long id) { this.id = id; }

    public long id() {
        if (id == null) throw new ExceptionMetier(CodeErreur.NON_CONNECTE);
        return id;
    }
}
