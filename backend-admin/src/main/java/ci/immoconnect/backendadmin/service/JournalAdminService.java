package ci.immoconnect.backendadmin.service;

import ci.immoconnect.backendadmin.entite.Administrateur;
import ci.immoconnect.backendadmin.entite.JournalAdministration;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class JournalAdminService {
    @PersistenceContext(unitName = "immoconnect-admin") EntityManager em;

    @Transactional(Transactional.TxType.REQUIRED)
    public void tracer(Long administrateurId, String action, String objetType, Long objetId, String detail) {
        JournalAdministration j = new JournalAdministration();
        if (administrateurId != null) j.setAdministrateur(em.getReference(Administrateur.class, administrateurId));
        j.setAction(action);
        j.setObjetType(objetType);
        j.setObjetId(objetId);
        j.setDetail(detail == null ? null : (detail.length() > 255 ? detail.substring(0, 255) : detail));
        em.persist(j);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void tracerToujours(Long administrateurId, String action, String objetType, Long objetId, String detail) {
        tracer(administrateurId, action, objetType, objetId, detail);
    }
}
