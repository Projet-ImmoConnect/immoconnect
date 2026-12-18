package ci.immoconnect.backend.service;

import ci.immoconnect.backend.entite.ParametrePlateforme;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@ApplicationScoped
public class ParametresService {
    @PersistenceContext EntityManager em;

    public int entier(String cle, int parDefaut) {
        ParametrePlateforme p = em.find(ParametrePlateforme.class, cle);
        if (p == null) return parDefaut;
        try { return Integer.parseInt(p.getValeur().trim()); } catch (NumberFormatException e) { return parDefaut; }
    }
}
