package ci.immoconnect.backend.depot;

import ci.immoconnect.backend.entite.CodeOtp;
import ci.immoconnect.commun.enums.ObjectifOtp;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;

@ApplicationScoped
public class CodeOtpRepository {
    @PersistenceContext EntityManager em;

    public Optional<CodeOtp> dernier(long utilisateurId, ObjectifOtp objectif) {
        return em.createQuery("select c from CodeOtp c where c.utilisateur.id = :u and c.objectif = :o and c.utilise = false order by c.creeLe desc", CodeOtp.class)
                .setParameter("u", utilisateurId).setParameter("o", objectif).setMaxResults(1).getResultStream().findFirst();
    }

    public Optional<CodeOtp> plusRecent(long utilisateurId, ObjectifOtp objectif) {
        return em.createQuery("select c from CodeOtp c where c.utilisateur.id = :u and c.objectif = :o order by c.creeLe desc", CodeOtp.class)
                .setParameter("u", utilisateurId).setParameter("o", objectif).setMaxResults(1).getResultStream().findFirst();
    }

    public void enregistrer(CodeOtp c) { if (c.getId() == null) em.persist(c); else em.merge(c); }
}
