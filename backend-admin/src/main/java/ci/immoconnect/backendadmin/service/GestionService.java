package ci.immoconnect.backendadmin.service;

import ci.immoconnect.backendadmin.entite.*;
import ci.immoconnect.backendadmin.erreurs.ExceptionMetier;
import ci.immoconnect.backendadmin.fichiers.Fichiers;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.*;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@ApplicationScoped
@Transactional
public class GestionService {
    private static final Set<TypePiece> PIECES_DE_BIEN = Set.of(TypePiece.ADU, TypePiece.ACD, TypePiece.TITRE_FONCIER);
    @PersistenceContext(unitName = "immoconnect-admin") EntityManager em;
    @Inject JournalAdminService journal;

    private <T> T trouver(Class<T> c, long id) {
        T t = em.find(c, id);
        if (t == null) throw new ExceptionMetier(CodeErreur.INTROUVABLE);
        return t;
    }

    private static String nom(Utilisateur u) { return u == null ? null : u.getPrenom() + " " + u.getNom(); }

    private static String logement(Logement l) { return l.getBien().getNom() + " · " + l.getNom(); }

    private void notifier(long utilisateur, String type, String texte, String objetType, Long objetId) {
        Notification n = new Notification();
        n.setUtilisateur(em.getReference(Utilisateur.class, utilisateur));
        n.setType(type);
        n.setTexte(texte.length() > 255 ? texte.substring(0, 252) + "..." : texte);
        n.setObjetType(objetType);
        n.setObjetId(objetId);
        n.setLue(Boolean.FALSE);
        n.setCreeeLe(OffsetDateTime.now());
        em.persist(n);
    }

    UtilisateurAdminDto utilisateur(Utilisateur u) {
        long biens = em.createQuery("select count(b) from Bien b where b.proprietaire.id = :u", Long.class).setParameter("u", u.getId()).getSingleResult();
        long contrats = em.createQuery("select count(c) from Contrat c where c.locataire.id = :u or c.logement.bien.proprietaire.id = :u", Long.class)
                .setParameter("u", u.getId()).getSingleResult();
        return new UtilisateurAdminDto(u.getId(), u.getTelephone(), u.getEmail(), u.getNom(), u.getPrenom(), u.getRole(), u.getStatut(),
                Boolean.TRUE.equals(u.getPieceExaminee()), u.getInscritLe(), u.getDerniereConnexion(),
                u.getTentativesEchouees() == null ? 0 : u.getTentativesEchouees(), u.getVerrouilleJusquA(), biens, contrats);
    }

    public List<UtilisateurAdminDto> utilisateurs(String role, String statut, String recherche) {
        StringBuilder q = new StringBuilder("select u from Utilisateur u where 1 = 1");
        if (role != null && !role.isBlank()) q.append(" and u.role = :r");
        if (statut != null && !statut.isBlank()) q.append(" and u.statut = :s");
        if (recherche != null && !recherche.isBlank()) q.append(" and (lower(u.nom) like :t or lower(u.prenom) like :t or u.telephone like :t)");
        q.append(" order by u.inscritLe desc");
        var r = em.createQuery(q.toString(), Utilisateur.class);
        if (role != null && !role.isBlank()) r.setParameter("r", Role.valueOf(role));
        if (statut != null && !statut.isBlank()) r.setParameter("s", StatutCompte.valueOf(statut));
        if (recherche != null && !recherche.isBlank()) r.setParameter("t", "%" + recherche.trim().toLowerCase().replace(" ", "") + "%");
        return r.setMaxResults(300).getResultList().stream().map(this::utilisateur).toList();
    }

    public UtilisateurDetailAdmin detailUtilisateur(long id) {
        Utilisateur u = trouver(Utilisateur.class, id);
        List<PieceDto> pieces = em.createQuery("select p from PieceAdministrative p where p.utilisateur.id = :u order by p.deposeeLe desc", PieceAdministrative.class)
                .setParameter("u", id).getResultList().stream().map(GestionService::piece).toList();
        List<LigneJournal> activite = em.createQuery("select j from JournalActivite j where j.utilisateur.id = :u order by j.dateHeure desc", JournalActivite.class)
                .setParameter("u", id).setMaxResults(20).getResultList().stream().map(GestionService::ligne).toList();
        List<BienResume> biens = em.createQuery("select b from Bien b where b.proprietaire.id = :u order by b.creeLe desc", Bien.class)
                .setParameter("u", id).getResultList().stream().map(this::bien).toList();
        List<ContratDto> contrats = em.createQuery("select c from Contrat c where c.locataire.id = :u or c.logement.bien.proprietaire.id = :u order by c.id desc", Contrat.class)
                .setParameter("u", id).getResultList().stream().map(this::contrat).toList();
        return new UtilisateurDetailAdmin(utilisateur(u), pieces, activite, biens, contrats);
    }

    @Transactional
    public UtilisateurAdminDto changerStatutUtilisateur(long admin, long id, boolean suspendre) {
        Utilisateur u = trouver(Utilisateur.class, id);
        if (u.getStatut() == StatutCompte.SUPPRIME) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        if (suspendre && u.getStatut() == StatutCompte.SUSPENDU) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        if (!suspendre && u.getStatut() != StatutCompte.SUSPENDU) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        u.setStatut(suspendre ? StatutCompte.SUSPENDU : StatutCompte.ACTIF);
        if (!suspendre) notifier(id, "COMPTE", "Votre compte a été réactivé par l’administration.", "UTILISATEUR", id);
        journal.tracer(admin, suspendre ? "UTILISATEUR_SUSPENDU" : "UTILISATEUR_REACTIVE", "UTILISATEUR", id, nom(u));
        return utilisateur(u);
    }

    @Transactional
    public UtilisateurAdminDto deverrouiller(long admin, long id) {
        Utilisateur u = trouver(Utilisateur.class, id);
        u.setTentativesEchouees(0);
        u.setVerrouilleJusquA(null);
        journal.tracer(admin, "UTILISATEUR_DEVERROUILLE", "UTILISATEUR", id, nom(u));
        return utilisateur(u);
    }

    static PieceDto piece(PieceAdministrative p) {
        Utilisateur u = p.getUtilisateur();
        return new PieceDto(p.getId(), u.getId(), nom(u), u.getRole(), u.getTelephone(), p.getTypePiece(), p.getNumeroPiece(), p.getDateExpiration(),
                p.getStatut(), p.getMotifRefus(), p.getDeposeeLe(), p.getBien() == null ? null : p.getBien().getId(),
                p.getBien() == null ? null : p.getBien().getNom(), p.getVerifieeLe());
    }

    public List<PieceDto> pieces(boolean aTraiterSeulement) {
        String q = "select p from PieceAdministrative p" + (aTraiterSeulement ? " where p.statut in :s" : "") + " order by p.deposeeLe";
        var r = em.createQuery(q, PieceAdministrative.class);
        if (aTraiterSeulement) r.setParameter("s", List.of(StatutPiece.DEPOSEE, StatutPiece.EN_VERIFICATION));
        return r.getResultList().stream().map(GestionService::piece).toList();
    }

    public PieceDto piece(long id) { return piece(trouver(PieceAdministrative.class, id)); }

    public FichierDto fichierPiece(long id) {
        PieceAdministrative p = trouver(PieceAdministrative.class, id);
        String chemin = p.getCheminFichier();
        String nom = chemin.contains("/") ? chemin.substring(chemin.lastIndexOf('/') + 1) : chemin;
        return new FichierDto(nom, Fichiers.lireBase64(chemin));
    }

    @Transactional
    public PieceDto deciderPiece(long admin, long id, boolean valider, String motif) {
        PieceAdministrative p = trouver(PieceAdministrative.class, id);
        if (p.getStatut() == StatutPiece.VERIFIEE || p.getStatut() == StatutPiece.REFUSEE) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        if (!valider && (motif == null || motif.isBlank())) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "motif");
        p.setStatut(valider ? StatutPiece.VERIFIEE : StatutPiece.REFUSEE);
        p.setMotifRefus(valider ? null : (motif.trim().length() > 255 ? motif.trim().substring(0, 255) : motif.trim()));
        p.setVerifieePar(em.getReference(Administrateur.class, admin));
        p.setVerifieeLe(OffsetDateTime.now());
        if (valider) {
            if (PIECES_DE_BIEN.contains(p.getTypePiece()) && p.getBien() != null) p.getBien().setProprieteExaminee(Boolean.TRUE);
            else p.getUtilisateur().setPieceExaminee(Boolean.TRUE);
        }
        notifier(p.getUtilisateur().getId(), "PIECE", valider ? "Votre pièce a été vérifiée par l’administration."
                : "Votre pièce a été refusée : " + p.getMotifRefus(), "PIECE", p.getId());
        journal.tracer(admin, valider ? "PIECE_VALIDEE" : "PIECE_REFUSEE", "PIECE", id, nom(p.getUtilisateur()) + " · " + p.getTypePiece());
        return piece(p);
    }

    static LigneJournal ligne(JournalActivite j) {
        return new LigneJournal(j.getId(), j.getDateHeure(), nom(j.getUtilisateur()), j.getRole(), j.getAction(), j.getObjetType(), j.getObjetId(), j.getDetail());
    }

    public List<LigneJournal> journal(String action, int page, int taille) {
        String q = "select j from JournalActivite j left join fetch j.utilisateur" + (action != null && !action.isBlank() ? " where j.action = :a" : "") + " order by j.dateHeure desc";
        var r = em.createQuery(q, JournalActivite.class);
        if (action != null && !action.isBlank()) r.setParameter("a", action);
        return r.setFirstResult(Math.max(page, 0) * taille).setMaxResults(taille).getResultList().stream().map(GestionService::ligne).toList();
    }

    BienResume bien(Bien b) {
        long logements = em.createQuery("select count(l) from Logement l where l.bien.id = :b", Long.class).setParameter("b", b.getId()).getSingleResult();
        long occupes = em.createQuery("select count(l) from Logement l where l.bien.id = :b and l.statut = :s", Long.class)
                .setParameter("b", b.getId()).setParameter("s", StatutLogement.OCCUPE).getSingleResult();
        return new BienResume(b.getId(), b.getType(), b.getNom(), b.getCommune(), b.getQuartier(), b.getStatut(), logements, occupes, b.getPublieLe(),
                nom(b.getProprietaire()), Boolean.TRUE.equals(b.getProprieteExaminee()));
    }

    public List<BienResume> biens() {
        return em.createQuery("select b from Bien b order by b.creeLe desc", Bien.class).setMaxResults(500).getResultList().stream().map(this::bien).toList();
    }

    ContratDto contrat(Contrat c) {
        Logement l = c.getLogement();
        Bien b = l.getBien();
        Utilisateur p = b.getProprietaire();
        Utilisateur t = c.getLocataire();
        boolean caution = c.getCautionFcfa() == null || c.getCautionFcfa().signum() == 0
                || em.createQuery("select count(p) from Paiement p where p.contrat.id = :c and p.type = :t and p.statut = :s", Long.class)
                .setParameter("c", c.getId()).setParameter("t", TypePaiement.CAUTION).setParameter("s", StatutPaiement.VALIDE).getSingleResult() > 0;
        return new ContratDto(c.getId(), c.getNumero(), l.getId(), l.getNom(), b.getNom(), b.getCommune(), t.getId(), nom(t), t.getTelephone(), nom(p),
                p.getTelephone(), c.getDebut(), c.getDureeMois(), c.getLoyerFcfa(), c.getChargesFcfa(), c.getJourEcheance(), c.getCautionFcfa(),
                c.getStatut(), c.getProposeLe(), c.getAccepteLe(), caution);
    }

    public List<ContratDto> contrats() {
        return em.createQuery("select c from Contrat c order by c.id desc", Contrat.class).setMaxResults(500).getResultList().stream().map(this::contrat).toList();
    }

    public List<PaiementDto> paiements() {
        return em.createQuery("select p from Paiement p order by p.initieLe desc", Paiement.class).setMaxResults(500).getResultList().stream().map(p -> {
            Contrat c = p.getContrat();
            List<Recu> r = em.createQuery("select r from Recu r where r.paiement.id = :p", Recu.class).setParameter("p", p.getId()).getResultList();
            return new PaiementDto(p.getId(), p.getReference(), c.getId(), c.getNumero(), logement(c.getLogement()), nom(c.getLocataire()),
                    nom(c.getLogement().getBien().getProprietaire()), p.getType(), p.getEcheance() == null ? null : p.getEcheance().getPeriode(),
                    p.getMontantFcfa(), p.getOperateur(), p.getNumeroPayeur(), p.getNomPayeur(), p.getReferenceOperateur(), p.getStatut(),
                    p.getInitieLe(), p.getValideLe(), r.isEmpty() ? null : r.get(0).getId(), r.isEmpty() ? null : r.get(0).getNumero());
        }).toList();
    }

    public List<AbonnementDto> abonnements() {
        return em.createQuery("select a from Abonnement a order by a.creeLe desc", Abonnement.class).setMaxResults(500).getResultList().stream().map(a -> {
            long publies = em.createQuery("select count(b) from Bien b where b.proprietaire.id = :u and b.statut = :s", Long.class)
                    .setParameter("u", a.getProprietaire().getId()).setParameter("s", StatutBien.PUBLIE).getSingleResult();
            return new AbonnementDto(a.getId(), a.getPlan().getId(), a.getPlan().getNom(), a.getStatut(), a.getDebut(), a.getFin(), a.getReferencePaiement(),
                    a.getPlan().getBiensMax(), publies, nom(a.getProprietaire()), a.getPlan().getPrixMensuelFcfa());
        }).toList();
    }

    @Transactional
    public void changerStatutAbonnement(long admin, long id, boolean suspendre) {
        Abonnement a = trouver(Abonnement.class, id);
        if (suspendre ? a.getStatut() == StatutAbonnement.SUSPENDU : a.getStatut() != StatutAbonnement.SUSPENDU) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        a.setStatut(suspendre ? StatutAbonnement.SUSPENDU : StatutAbonnement.ACTIF);
        notifier(a.getProprietaire().getId(), "ABONNEMENT", suspendre ? "Votre abonnement a été suspendu par l’administration." : "Votre abonnement a été rétabli.",
                "ABONNEMENT", id);
        journal.tracer(admin, suspendre ? "ABONNEMENT_SUSPENDU" : "ABONNEMENT_RETABLI", "ABONNEMENT", id, nom(a.getProprietaire()));
    }

    public List<PlanDto> plans() {
        return em.createQuery("select p from PlanAbonnement p order by p.prixMensuelFcfa", PlanAbonnement.class).getResultList().stream().map(p -> {
            long abonnes = em.createQuery("select count(a) from Abonnement a where a.plan.id = :p and a.statut in :s", Long.class)
                    .setParameter("p", p.getId()).setParameter("s", List.of(StatutAbonnement.ACTIF, StatutAbonnement.ESSAI)).getSingleResult();
            return new PlanDto(p.getId(), p.getNom(), p.getBiensMax(), p.getPrixMensuelFcfa(), p.getDureeMois(), Boolean.TRUE.equals(p.getActif()), abonnes);
        }).toList();
    }

    @Transactional
    public List<PlanDto> enregistrerPlan(long admin, Long id, PlanSaisie s) {
        if (s.nom() == null || s.nom().isBlank() || s.nom().trim().length() > 40) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "nom");
        if (s.prixMensuelFcfa() == null || s.prixMensuelFcfa().signum() < 0) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "prix");
        if (s.dureeMois() < 1) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "duree");
        if (s.biensMax() != null && s.biensMax() < 1) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "biensMax");
        long meme = id != null ? 0 : em.createQuery("select count(p) from PlanAbonnement p where lower(p.nom) = :n", Long.class)
                .setParameter("n", s.nom().trim().toLowerCase()).getSingleResult();
        if (id != null) meme = em.createQuery("select count(p) from PlanAbonnement p where lower(p.nom) = :n and p.id <> :id", Long.class)
                .setParameter("n", s.nom().trim().toLowerCase()).setParameter("id", id).getSingleResult();
        if (meme > 0) throw new ExceptionMetier(CodeErreur.NOM_DEJA_UTILISE, "nom");
        PlanAbonnement p = id == null ? new PlanAbonnement() : trouver(PlanAbonnement.class, id);
        p.setNom(s.nom().trim());
        p.setBiensMax(s.biensMax());
        p.setPrixMensuelFcfa(s.prixMensuelFcfa());
        p.setDureeMois(s.dureeMois());
        p.setActif(s.actif());
        if (id == null) em.persist(p);
        journal.tracer(admin, id == null ? "PLAN_CREE" : "PLAN_MODIFIE", "PLAN", id, p.getNom());
        em.flush();
        return plans();
    }

    private LitigeDto litige(Litige l, boolean messages) {
        Logement lg = l.getLogement();
        List<Contrat> c = em.createQuery("select c from Contrat c where c.logement.id = :l order by c.id desc", Contrat.class)
                .setParameter("l", lg.getId()).setMaxResults(1).getResultList();
        List<MessageDto> m = messages ? em.createQuery("select m from MessageLitige m where m.litige.id = :l order by m.envoyeLe", MessageLitige.class)
                .setParameter("l", l.getId()).getResultList().stream()
                .map(x -> new MessageDto(x.getId(), x.getAdministrateur() != null, x.getAdministrateur() != null ? "Médiateur IMMOConnect" : nom(x.getAuteur()),
                        x.getContenu(), x.getEnvoyeLe(), x.getAdministrateur() != null)).toList() : List.of();
        return new LitigeDto(l.getId(), l.getReference(), lg.getId(), logement(lg), nom(l.getOuvertPar()), nom(lg.getBien().getProprietaire()),
                c.isEmpty() ? null : nom(c.get(0).getLocataire()), l.getMotif(), l.getStatut(), l.getNotes(), l.getOuvertLe(), l.getClosLe(),
                l.getReclamation() == null ? null : l.getReclamation().getId(), m);
    }

    public List<LitigeDto> litiges() {
        return em.createQuery("select l from Litige l order by l.ouvertLe desc", Litige.class).getResultList().stream().map(l -> litige(l, false)).toList();
    }

    public LitigeDto litige(long id) { return litige(trouver(Litige.class, id), true); }

    private void notifierParties(Litige l, String texte) {
        Logement lg = l.getLogement();
        notifier(lg.getBien().getProprietaire().getId(), "LITIGE", texte, "LITIGE", l.getId());
        List<Contrat> c = em.createQuery("select c from Contrat c where c.logement.id = :l order by c.id desc", Contrat.class)
                .setParameter("l", lg.getId()).setMaxResults(1).getResultList();
        long locataire = !c.isEmpty() ? c.get(0).getLocataire().getId() : l.getOuvertPar().getId();
        if (locataire != lg.getBien().getProprietaire().getId()) notifier(locataire, "LITIGE", texte, "LITIGE", l.getId());
    }

    @Transactional
    public LitigeDto deciderLitige(long admin, long id, LitigeDecision d) {
        Litige l = trouver(Litige.class, id);
        if (d.statut() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "statut");
        if (l.getStatut() == StatutLitige.CLOS || l.getStatut() == StatutLitige.RESOLU_AMIABLE || l.getStatut() == StatutLitige.SANS_ACCORD)
            throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        l.setStatut(d.statut());
        if (d.notes() != null) l.setNotes(d.notes().trim());
        boolean clos = d.statut() != StatutLitige.OUVERT && d.statut() != StatutLitige.EN_MEDIATION;
        if (clos) l.setClosLe(OffsetDateTime.now());
        notifierParties(l, "Litige " + l.getReference() + " : " + switch (d.statut()) {
            case OUVERT -> "rouvert"; case EN_MEDIATION -> "pris en charge par un médiateur"; case RESOLU_AMIABLE -> "résolu à l’amiable";
            case CLOS -> "clos"; case SANS_ACCORD -> "clos sans accord";
        } + ".");
        journal.tracer(admin, "LITIGE_" + d.statut().name(), "LITIGE", id, l.getReference());
        return litige(l, true);
    }

    @Transactional
    public LitigeDto messageLitige(long admin, long id, String texte) {
        Litige l = trouver(Litige.class, id);
        if (texte == null || texte.isBlank()) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "texte");
        if (l.getStatut() == StatutLitige.OUVERT) l.setStatut(StatutLitige.EN_MEDIATION);
        MessageLitige m = new MessageLitige();
        m.setLitige(l);
        m.setAdministrateur(em.getReference(Administrateur.class, admin));
        m.setContenu(texte.trim());
        m.setEnvoyeLe(OffsetDateTime.now());
        em.persist(m);
        notifierParties(l, "Nouveau message du médiateur sur le litige " + l.getReference() + ".");
        journal.tracer(admin, "LITIGE_MESSAGE", "LITIGE", id, l.getReference());
        em.flush();
        return litige(l, true);
    }

    private DemandeScDto demande(DemandeServiceClient d, boolean messages) {
        List<MessageDto> m = messages ? em.createQuery("select m from MessageServiceClient m where m.demande.id = :d order by m.envoyeLe", MessageServiceClient.class)
                .setParameter("d", d.getId()).getResultList().stream()
                .map(x -> new MessageDto(x.getId(), x.getAdministrateur() != null, x.getAdministrateur() != null ? "Service client" : nom(x.getAuteur()),
                        x.getContenu(), x.getEnvoyeLe(), x.getAdministrateur() != null)).toList() : List.of();
        return new DemandeScDto(d.getId(), d.getNumero(), d.getSujet(), d.getStatut(), d.getCreeeLe(), d.getCloseLe(), nom(d.getUtilisateur()),
                d.getUtilisateur().getTelephone(), m);
    }

    public List<DemandeScDto> demandes() {
        return em.createQuery("select d from DemandeServiceClient d order by d.creeeLe desc", DemandeServiceClient.class).getResultList().stream()
                .map(d -> demande(d, false)).toList();
    }

    public DemandeScDto demande(long id) { return demande(trouver(DemandeServiceClient.class, id), true); }

    @Transactional
    public DemandeScDto repondre(long admin, long id, String texte) {
        DemandeServiceClient d = trouver(DemandeServiceClient.class, id);
        if (texte == null || texte.isBlank()) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "texte");
        if (d.getStatut() == StatutDemande.CLOSE) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        MessageServiceClient m = new MessageServiceClient();
        m.setDemande(d);
        m.setAdministrateur(em.getReference(Administrateur.class, admin));
        m.setContenu(texte.trim());
        m.setEnvoyeLe(OffsetDateTime.now());
        em.persist(m);
        d.setStatut(StatutDemande.EN_COURS);
        notifier(d.getUtilisateur().getId(), "SERVICE_CLIENT", "Le service client a répondu à votre demande " + d.getNumero() + ".", "DEMANDE", id);
        journal.tracer(admin, "DEMANDE_REPONSE", "DEMANDE", id, d.getNumero());
        em.flush();
        return demande(d, true);
    }

    @Transactional
    public DemandeScDto clore(long admin, long id) {
        DemandeServiceClient d = trouver(DemandeServiceClient.class, id);
        if (d.getStatut() == StatutDemande.CLOSE) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
        d.setStatut(StatutDemande.CLOSE);
        d.setCloseLe(OffsetDateTime.now());
        notifier(d.getUtilisateur().getId(), "SERVICE_CLIENT", "Votre demande " + d.getNumero() + " est close.", "DEMANDE", id);
        journal.tracer(admin, "DEMANDE_CLOSE", "DEMANDE", id, d.getNumero());
        return demande(d, true);
    }

    public SecuriteDto securite() {
        List<UtilisateurAdminDto> verrouilles = em.createQuery("select u from Utilisateur u where u.verrouilleJusquA > :n or u.tentativesEchouees > 0 order by u.verrouilleJusquA desc", Utilisateur.class)
                .setParameter("n", OffsetDateTime.now()).setMaxResults(100).getResultList().stream().map(this::utilisateur).toList();
        List<LigneJournal> echecs = em.createQuery("select j from JournalActivite j left join fetch j.utilisateur where j.action in :a order by j.dateHeure desc", JournalActivite.class)
                .setParameter("a", List.of("CONNEXION_ECHOUEE", "CONNEXION_BLOQUEE")).setMaxResults(50).getResultList().stream().map(GestionService::ligne).toList();
        List<LigneJournal> admin = em.createQuery("select j from JournalAdministration j left join fetch j.administrateur order by j.dateHeure desc", JournalAdministration.class)
                .setMaxResults(50).getResultList().stream()
                .map(j -> new LigneJournal(j.getId(), j.getDateHeure(), j.getAdministrateur() == null ? null : j.getAdministrateur().getPrenom() + " " + j.getAdministrateur().getNom(),
                        "ADMINISTRATEUR", j.getAction(), j.getObjetType(), j.getObjetId(), j.getDetail())).toList();
        return new SecuriteDto(verrouilles, echecs, admin);
    }

    public List<ParametreDto> parametres() {
        return em.createQuery("select p from ParametrePlateforme p order by p.cle", ParametrePlateforme.class).getResultList().stream()
                .map(p -> new ParametreDto(p.getCle(), p.getValeur(), p.getDescription(), p.getModifieLe())).toList();
    }

    @Transactional
    public List<ParametreDto> modifierParametre(long admin, String cle, String valeur) {
        ParametrePlateforme p = em.find(ParametrePlateforme.class, cle);
        if (p == null) throw new ExceptionMetier(CodeErreur.INTROUVABLE);
        if (valeur == null || valeur.isBlank() || valeur.trim().length() > 255) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "valeur");
        String ancien = p.getValeur();
        if (ancien.matches("\\d+") && !valeur.trim().matches("\\d+")) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "valeur");
        p.setValeur(valeur.trim());
        journal.tracer(admin, "PARAMETRE_MODIFIE", "PARAMETRE", null, cle + " : " + ancien + " → " + valeur.trim());
        em.flush();
        return parametres();
    }
}
