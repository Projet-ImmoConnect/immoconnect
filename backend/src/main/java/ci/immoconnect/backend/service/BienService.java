package ci.immoconnect.backend.service;

import ci.immoconnect.backend.entite.*;
import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.backend.fichiers.Fichiers;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.*;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@ApplicationScoped
@Transactional
public class BienService {
    @PersistenceContext EntityManager em;
    @Inject JournalService journal;
    @Inject ParametresService parametres;

    public List<BienResume> lister(long proprietaire) {
        return em.createQuery("select b from Bien b where b.proprietaire.id = :u order by b.creeLe desc", Bien.class)
                .setParameter("u", proprietaire).getResultList().stream().map(this::resume).toList();
    }

    BienResume resume(Bien b) {
        long logements = em.createQuery("select count(l) from Logement l where l.bien.id = :b", Long.class).setParameter("b", b.getId()).getSingleResult();
        long occupes = em.createQuery("select count(l) from Logement l where l.bien.id = :b and l.statut = :s", Long.class)
                .setParameter("b", b.getId()).setParameter("s", StatutLogement.OCCUPE).getSingleResult();
        return new BienResume(b.getId(), b.getType(), b.getNom(), b.getCommune(), b.getQuartier(), b.getStatut(), logements, occupes,
                b.getPublieLe(), Outils.nom(b.getProprietaire()), Boolean.TRUE.equals(b.getProprieteExaminee()));
    }

    public BienDetail detail(long proprietaire, long id) {
        Bien b = Outils.trouver(em, Bien.class, id);
        Outils.verifier(b.getProprietaire().getId() == proprietaire);
        return detail(b, true);
    }

    BienDetail detail(Bien b, boolean avecPhotos) {
        List<LogementDto> logements = em.createQuery("select l from Logement l where l.bien.id = :b order by l.id", Logement.class)
                .setParameter("b", b.getId()).getResultList().stream().map(this::logement).toList();
        List<PhotoDto> photos = avecPhotos ? em.createQuery("select p from Photo p where p.bien.id = :b order by p.ordre", Photo.class)
                .setParameter("b", b.getId()).getResultList().stream()
                .map(p -> new PhotoDto(p.getId(), p.getOrdre(), Fichiers.lireBase64(p.getCheminFichier())))
                .filter(p -> p.donnees() != null).toList() : List.of();
        return new BienDetail(b.getId(), b.getType(), b.getNom(), b.getDescription(), b.getNombreNiveaux(), b.getCommune(), b.getQuartier(),
                b.getRueRepere(), b.getPrecisions(), b.getStatut(), Boolean.TRUE.equals(b.getProprieteExaminee()), b.getPublieLe(), logements, photos);
    }

    LogementDto logement(Logement l) {
        List<Contrat> c = em.createQuery("select c from Contrat c where c.logement.id = :l and c.statut in :s order by c.id desc", Contrat.class)
                .setParameter("l", l.getId()).setParameter("s", List.of(StatutContrat.PROPOSE, StatutContrat.ACCEPTE)).setMaxResults(1).getResultList();
        if (!c.isEmpty()) return Outils.logementDto(l, c.get(0));
        LogementDto d = Outils.logementDto(l, null);
        List<CodeInvitation> codes = em.createQuery("select c from CodeInvitation c where c.logement.id = :l and c.statut = :s order by c.id desc", CodeInvitation.class)
                .setParameter("l", l.getId()).setParameter("s", StatutCode.CONFIRME).setMaxResults(1).getResultList();
        if (codes.isEmpty() || l.getStatut() != StatutLogement.OCCUPE) return d;
        Utilisateur t = codes.get(0).getUtilisePar();
        return new LogementDto(d.id(), d.bienId(), d.bienNom(), d.bienType(), d.nom(), d.etage(), d.nombrePieces(), d.surfaceM2(), d.meuble(),
                d.loyerFcfa(), d.chargesFcfa(), d.cautionMois(), d.statut(), t.getId(), Outils.nom(t), null, null);
    }

    public List<LogementDto> logements(long proprietaire) {
        return em.createQuery("select l from Logement l where l.bien.proprietaire.id = :u and l.bien.statut = :s order by l.bien.nom, l.id", Logement.class)
                .setParameter("u", proprietaire).setParameter("s", StatutBien.PUBLIE).getResultList().stream().map(this::logement).toList();
    }

    @Transactional
    public BienDetail publier(long proprietaire, BienSaisie s) {
        Utilisateur u = Outils.trouver(em, Utilisateur.class, proprietaire);
        if (s.type() == null) throw new ExceptionMetier(CodeErreur.BIEN_INCOMPLET, "type", "{champ}", "le type de bien");
        String nom = Validation.texte(s.nom(), "nom", 100);
        String commune = Validation.texte(s.commune(), "commune", 60);
        if (s.logements() == null || s.logements().isEmpty())
            throw new ExceptionMetier(CodeErreur.BIEN_INCOMPLET, "logements", "{champ}", "au moins un logement");
        List<String> photos = s.photos() == null ? List.of() : s.photos();
        int maxPhotos = parametres.entier("photos_max_par_bien", 6);
        if (photos.size() > maxPhotos) throw new ExceptionMetier(CodeErreur.TROP_DE_FICHIERS);
        verifierPlan(proprietaire);

        Bien b = new Bien();
        b.setProprietaire(u);
        b.setType(s.type());
        b.setNom(nom);
        b.setDescription(Outils.texteFacultatif(s.description(), "description", 2000));
        if (s.nombreNiveaux() != null && s.nombreNiveaux() < 1) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "nombreNiveaux");
        b.setNombreNiveaux(s.nombreNiveaux());
        b.setCommune(commune);
        b.setQuartier(Outils.texteFacultatif(s.quartier(), "quartier", 80));
        b.setRueRepere(Outils.texteFacultatif(s.rueRepere(), "rueRepere", 150));
        b.setPrecisions(Outils.texteFacultatif(s.precisions(), "precisions", 255));
        b.setStatut(StatutBien.PUBLIE);
        b.setPublieLe(OffsetDateTime.now());
        em.persist(b);
        em.flush();

        Set<String> noms = new HashSet<>();
        for (LogementSaisie ls : s.logements()) {
            Logement l = nouveauLogement(b, ls);
            if (!noms.add(l.getNom().toLowerCase())) throw new ExceptionMetier(CodeErreur.NOM_DEJA_UTILISE, "logements");
            em.persist(l);
        }
        int taille = parametres.entier("photo_taille_max_mo", 2);
        int ordre = 1;
        for (String donnees : photos) {
            Photo p = new Photo();
            p.setBien(b);
            p.setOrdre(ordre++);
            p.setCheminFichier(Fichiers.enregistrer("photos/" + b.getId(), donnees, taille, false));
            em.persist(p);
        }
        journal.tracer(proprietaire, "PROPRIETAIRE", "BIEN_PUBLIE", "BIEN", b.getId(), b.getNom());
        em.flush();
        return detail(b, true);
    }

    private Logement nouveauLogement(Bien b, LogementSaisie ls) {
        Logement l = new Logement();
        l.setBien(b);
        l.setNom(Validation.texte(ls.nom(), "logements", 50));
        l.setEtage(Outils.texteFacultatif(ls.etage(), "etage", 20));
        if (ls.nombrePieces() != null && ls.nombrePieces() < 1) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "nombrePieces");
        l.setNombrePieces(ls.nombrePieces());
        if (ls.surfaceM2() != null && ls.surfaceM2().signum() <= 0) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "surface");
        l.setSurfaceM2(ls.surfaceM2());
        l.setMeuble(ls.meuble());
        if (ls.loyerFcfa() == null || ls.loyerFcfa().signum() <= 0) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "loyer");
        l.setLoyerFcfa(ls.loyerFcfa());
        BigDecimal charges = ls.chargesFcfa() == null ? BigDecimal.ZERO : ls.chargesFcfa();
        if (charges.signum() < 0) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "charges");
        l.setChargesFcfa(charges);
        if (ls.cautionMois() < 0 || ls.cautionMois() > parametres.entier("caution_mois_max", 2)) throw new ExceptionMetier(CodeErreur.CAUTION_TROP_ELEVEE, "caution");
        l.setCautionMois(ls.cautionMois());
        l.setStatut(StatutLogement.LIBRE);
        return l;
    }

    void verifierPlan(long proprietaire) {
        List<Abonnement> a = em.createQuery("select a from Abonnement a where a.proprietaire.id = :u and a.statut in :s order by a.id desc", Abonnement.class)
                .setParameter("u", proprietaire).setParameter("s", List.of(StatutAbonnement.ACTIF, StatutAbonnement.ESSAI)).setMaxResults(1).getResultList();
        Integer max;
        if (!a.isEmpty() && (a.get(0).getFin() == null || !a.get(0).getFin().isBefore(Outils.aujourdhui()))) {
            max = a.get(0).getPlan().getBiensMax();
        } else {
            List<PlanAbonnement> gratuit = em.createQuery("select p from PlanAbonnement p where p.prixMensuelFcfa = 0 order by p.id", PlanAbonnement.class)
                    .setMaxResults(1).getResultList();
            max = gratuit.isEmpty() ? null : gratuit.get(0).getBiensMax();
        }
        if (max == null) return;
        long publies = em.createQuery("select count(b) from Bien b where b.proprietaire.id = :u and b.statut = :s", Long.class)
                .setParameter("u", proprietaire).setParameter("s", StatutBien.PUBLIE).getSingleResult();
        if (publies >= max) throw new ExceptionMetier(CodeErreur.LIMITE_DU_PLAN, null, "{n}", String.valueOf(max));
    }

    @Transactional
    public BienDetail ajouterLogement(long proprietaire, long bienId, LogementSaisie s) {
        Bien b = Outils.trouver(em, Bien.class, bienId);
        Outils.verifier(b.getProprietaire().getId() == proprietaire);
        Logement l = nouveauLogement(b, s);
        long meme = em.createQuery("select count(l) from Logement l where l.bien.id = :b and lower(l.nom) = :n", Long.class)
                .setParameter("b", bienId).setParameter("n", l.getNom().toLowerCase()).getSingleResult();
        if (meme > 0) throw new ExceptionMetier(CodeErreur.NOM_DEJA_UTILISE, "nom");
        em.persist(l);
        em.flush();
        journal.tracer(proprietaire, "PROPRIETAIRE", "LOGEMENT_AJOUTE", "LOGEMENT", l.getId(), Outils.logement(l));
        em.flush();
        return detail(b, true);
    }

    @Transactional
    public BienDetail modifierLogement(long proprietaire, long logementId, LogementSaisie s) {
        Logement l = Outils.trouver(em, Logement.class, logementId);
        Outils.verifier(l.getBien().getProprietaire().getId() == proprietaire);
        if (s.loyerFcfa() == null || s.loyerFcfa().signum() <= 0) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "loyer");
        if (s.cautionMois() < 0 || s.cautionMois() > 2) throw new ExceptionMetier(CodeErreur.CAUTION_TROP_ELEVEE, "caution");
        l.setLoyerFcfa(s.loyerFcfa());
        l.setChargesFcfa(s.chargesFcfa() == null ? BigDecimal.ZERO : s.chargesFcfa().max(BigDecimal.ZERO));
        l.setCautionMois(s.cautionMois());
        l.setMeuble(s.meuble());
        if (s.nombrePieces() != null && s.nombrePieces() > 0) l.setNombrePieces(s.nombrePieces());
        journal.tracer(proprietaire, "PROPRIETAIRE", "LOGEMENT_MODIFIE", "LOGEMENT", l.getId(), Outils.logement(l));
        return detail(l.getBien(), true);
    }

    @Transactional
    public BienDetail changerStatut(long proprietaire, long id, boolean publier) {
        Bien b = Outils.trouver(em, Bien.class, id);
        Outils.verifier(b.getProprietaire().getId() == proprietaire);
        if (publier) {
            Outils.etat(b.getStatut() != StatutBien.PUBLIE);
            verifierPlan(proprietaire);
            b.setStatut(StatutBien.PUBLIE);
            b.setPublieLe(OffsetDateTime.now());
        } else {
            Outils.etat(b.getStatut() == StatutBien.PUBLIE);
            long occupes = em.createQuery("select count(l) from Logement l where l.bien.id = :b and l.statut = :s", Long.class)
                    .setParameter("b", id).setParameter("s", StatutLogement.OCCUPE).getSingleResult();
            if (occupes > 0) throw new ExceptionMetier(CodeErreur.CONTRAT_EN_COURS);
            b.setStatut(StatutBien.RETIRE);
        }
        journal.tracer(proprietaire, "PROPRIETAIRE", publier ? "BIEN_PUBLIE" : "BIEN_RETIRE", "BIEN", id, b.getNom());
        return detail(b, true);
    }

    @Transactional
    public BienDetail ajouterPhoto(long proprietaire, long id, String donnees) {
        Bien b = Outils.trouver(em, Bien.class, id);
        Outils.verifier(b.getProprietaire().getId() == proprietaire);
        List<Integer> ordres = em.createQuery("select p.ordre from Photo p where p.bien.id = :b", Integer.class).setParameter("b", id).getResultList();
        int max = Math.min(6, parametres.entier("photos_max_par_bien", 6));
        if (ordres.size() >= max) throw new ExceptionMetier(CodeErreur.TROP_DE_FICHIERS);
        int ordre = 1;
        while (ordres.contains(ordre)) ordre++;
        Photo p = new Photo();
        p.setBien(b);
        p.setOrdre(ordre);
        p.setCheminFichier(Fichiers.enregistrer("photos/" + id, donnees, parametres.entier("photo_taille_max_mo", 2), false));
        em.persist(p);
        em.flush();
        return detail(b, true);
    }

    @Transactional
    public BienDetail supprimerPhoto(long proprietaire, long photoId) {
        Photo p = Outils.trouver(em, Photo.class, photoId);
        Bien b = p.getBien();
        Outils.verifier(b.getProprietaire().getId() == proprietaire);
        String chemin = p.getCheminFichier();
        em.remove(p);
        em.flush();
        Fichiers.supprimer(chemin);
        return detail(b, true);
    }
}
