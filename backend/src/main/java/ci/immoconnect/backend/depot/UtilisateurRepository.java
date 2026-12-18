package ci.immoconnect.backend.depot;

import ci.immoconnect.backend.entite.Utilisateur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;

@ApplicationScoped
public class UtilisateurRepository {
    @PersistenceContext EntityManager em;

    public Optional<Utilisateur> parId(long id) { return Optional.ofNullable(em.find(Utilisateur.class, id)); }

    public Optional<Utilisateur> parTelephone(String telephone) {
        return em.createQuery("select u from Utilisateur u where u.telephone = :t", Utilisateur.class)
                .setParameter("t", telephone).getResultStream().findFirst();
    }

    public boolean emailUtilise(String email) {
        return !em.createQuery("select u.id from Utilisateur u where lower(u.email) = lower(:e)", Long.class)
                .setParameter("e", email).setMaxResults(1).getResultList().isEmpty();
    }

    public void enregistrer(Utilisateur u) { if (u.getId() == null) em.persist(u); else em.merge(u); }
}
