package ci.immoconnect.backend.service;

import ci.immoconnect.backend.entite.Notification;
import ci.immoconnect.backend.entite.Utilisateur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class NotificationService {
    @PersistenceContext EntityManager em;

    @Transactional
    public void notifier(long utilisateurId, String type, String texte, String objetType, Long objetId) {
        Notification n = new Notification();
        n.setUtilisateur(em.getReference(Utilisateur.class, utilisateurId));
        n.setType(type);
        n.setTexte(texte != null && texte.length() > 255 ? texte.substring(0, 252) + "..." : texte);
        n.setObjetType(objetType);
        n.setObjetId(objetId);
        em.persist(n);
    }
}
