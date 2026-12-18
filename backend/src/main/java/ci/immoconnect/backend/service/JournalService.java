package ci.immoconnect.backend.service;

import ci.immoconnect.backend.entite.JournalActivite;
import ci.immoconnect.backend.entite.Utilisateur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class JournalService {
    @PersistenceContext EntityManager em;

    @Transactional(Transactional.TxType.REQUIRED)
    public void tracer(Long utilisateurId, String role, String action, String objetType, Long objetId, String detail) {
        JournalActivite j = new JournalActivite();
        if (utilisateurId != null) j.setUtilisateur(em.getReference(Utilisateur.class, utilisateurId));
        j.setRole(role);
        j.setAction(action);
        j.setObjetType(objetType);
        j.setObjetId(objetId);
        j.setDetail(detail == null ? null : (detail.length() > 255 ? detail.substring(0, 255) : detail));
        em.persist(j);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void tracerToujours(Long utilisateurId, String role, String action, String objetType, Long objetId, String detail) {
        tracer(utilisateurId, role, action, objetType, objetId, detail);
    }
}
