package ci.immoconnect.backendadmin.service;

import ci.immoconnect.backendadmin.entite.JournalActivite;
import ci.immoconnect.commun.dto.LigneJournal;
import ci.immoconnect.commun.dto.TableauDeBord;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@ApplicationScoped
public class TableauService {
    @PersistenceContext(unitName = "immoconnect-admin") EntityManager em;

    public TableauDeBord tableau() {
        return new TableauDeBord(
                compter("select count(u) from Utilisateur u"),
                compter("select count(u) from Utilisateur u where u.role = ci.immoconnect.commun.enums.Role.PROPRIETAIRE"),
                compter("select count(u) from Utilisateur u where u.role = ci.immoconnect.commun.enums.Role.LOCATAIRE"),
                compter("select count(p) from PieceAdministrative p where p.statut in "
                        + "(ci.immoconnect.commun.enums.StatutPiece.DEPOSEE, ci.immoconnect.commun.enums.StatutPiece.EN_VERIFICATION)"),
                compter("select count(l) from Litige l where l.statut in "
                        + "(ci.immoconnect.commun.enums.StatutLitige.OUVERT, ci.immoconnect.commun.enums.StatutLitige.EN_MEDIATION)"),
                compter("select count(a) from Abonnement a where a.statut in "
                        + "(ci.immoconnect.commun.enums.StatutAbonnement.ESSAI, ci.immoconnect.commun.enums.StatutAbonnement.ACTIF)"),
                compter("select count(d) from DemandeServiceClient d where d.statut <> ci.immoconnect.commun.enums.StatutDemande.CLOSE"),
                activite(8));
    }

    public List<LigneJournal> activite(int nombre) {
        return em.createQuery("select j from JournalActivite j left join fetch j.utilisateur order by j.dateHeure desc", JournalActivite.class)
                .setMaxResults(nombre).getResultList().stream()
                .map(j -> new LigneJournal(j.getId(), j.getDateHeure(),
                        j.getUtilisateur() == null ? null : j.getUtilisateur().getPrenom() + " " + j.getUtilisateur().getNom(),
                        j.getRole(), j.getAction(), j.getObjetType(), j.getObjetId(), j.getDetail()))
                .toList();
    }

    private long compter(String jpql) { return em.createQuery(jpql, Long.class).getSingleResult(); }
}
