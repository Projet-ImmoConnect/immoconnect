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
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@ApplicationScoped
@Transactional
public class EchangeService {
    @PersistenceContext EntityManager em;
    @Inject JournalService journal;
    @Inject NotificationService notifications;
    @Inject ParametresService parametres;

    private String message(String texte) {
        if (texte == null || texte.isBlank()) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "texte");
        if (texte.trim().length() > parametres.entier("message_longueur_max", 1000)) throw new ExceptionMetier(CodeErreur.MESSAGE_TROP_LONG, "texte");
        return texte.trim();
    }

    private Conversation conversation(long utilisateur, long id) {
        Conversation c = Outils.trouver(em, Conversation.class, id);
        Outils.verifier(c.getProprietaire().getId() == utilisateur || c.getLocataire().getId() == utilisateur);
        return c;
    }

    public List<ConversationDto> conversations(long utilisateur) {
        List<Conversation> l = em.createQuery("select c from Conversation c where c.proprietaire.id = :u or c.locataire.id = :u order by c.creeeLe desc", Conversation.class)
                .setParameter("u", utilisateur).getResultList();
        return l.stream().map(c -> {
            Utilisateur autre = c.getProprietaire().getId() == utilisateur ? c.getLocataire() : c.getProprietaire();
            List<Message> dernier = em.createQuery("select m from Message m where m.conversation.id = :c order by m.envoyeLe desc", Message.class)
                    .setParameter("c", c.getId()).setMaxResults(1).getResultList();
            long nonLus = em.createQuery("select count(m) from Message m where m.conversation.id = :c and m.expediteur.id <> :u and m.luLe is null", Long.class)
                    .setParameter("c", c.getId()).setParameter("u", utilisateur).getSingleResult();
            return new ConversationDto(c.getId(), Outils.nom(autre), Outils.logement(c.getLogement()),
                    dernier.isEmpty() ? null : dernier.get(0).getContenu(), dernier.isEmpty() ? c.getCreeeLe() : dernier.get(0).getEnvoyeLe(), nonLus);
        }).sorted((a, b) -> b.derniereDate().compareTo(a.derniereDate())).toList();
    }

    @Transactional
    public List<MessageDto> messages(long utilisateur, long id) {
        conversation(utilisateur, id);
        List<Message> l = em.createQuery("select m from Message m where m.conversation.id = :c order by m.envoyeLe", Message.class)
                .setParameter("c", id).getResultList();
        OffsetDateTime maintenant = OffsetDateTime.now();
        for (Message m : l) if (m.getExpediteur().getId() != utilisateur && m.getLuLe() == null) m.setLuLe(maintenant);
        return l.stream().map(m -> new MessageDto(m.getId(), m.getExpediteur().getId() == utilisateur, Outils.nom(m.getExpediteur()),
                m.getContenu(), m.getEnvoyeLe(), false)).toList();
    }

    @Transactional
    public List<MessageDto> envoyer(long utilisateur, long id, String texte) {
        Conversation c = conversation(utilisateur, id);
        Message m = new Message();
        m.setConversation(c);
        m.setExpediteur(em.getReference(Utilisateur.class, utilisateur));
        m.setContenu(message(texte));
        m.setEnvoyeLe(OffsetDateTime.now());
        em.persist(m);
        Utilisateur moi = Outils.trouver(em, Utilisateur.class, utilisateur);
        long autre = c.getProprietaire().getId() == utilisateur ? c.getLocataire().getId() : c.getProprietaire().getId();
        notifications.notifier(autre, "MESSAGE", "Nouveau message de " + Outils.nom(moi) + ".", "CONVERSATION", c.getId());
        em.flush();
        return messages(utilisateur, id);
    }

    private boolean locataireDu(long utilisateur, Logement l) {
        return em.createQuery("select count(c) from CodeInvitation c where c.logement.id = :l and c.utilisePar.id = :u and c.statut = :s", Long.class)
                .setParameter("l", l.getId()).setParameter("u", utilisateur).setParameter("s", StatutCode.CONFIRME).getSingleResult() > 0;
    }

    private Reclamation reclamation(long utilisateur, long id) {
        Reclamation r = Outils.trouver(em, Reclamation.class, id);
        Outils.verifier(r.getAuteur().getId() == utilisateur || r.getLogement().getBien().getProprietaire().getId() == utilisateur);
        return r;
    }

    private ReclamationDto dto(Reclamation r, boolean images) {
        List<PhotoDto> im = images ? em.createQuery("select i from ImageReclamation i where i.reclamation.id = :r order by i.ordre", ImageReclamation.class)
                .setParameter("r", r.getId()).getResultList().stream()
                .map(i -> new PhotoDto(i.getId(), i.getOrdre(), Fichiers.lireBase64(i.getCheminFichier()))).filter(p -> p.donnees() != null).toList() : List.of();
        List<Long> litige = em.createQuery("select l.id from Litige l where l.reclamation.id = :r", Long.class).setParameter("r", r.getId()).getResultList();
        return new ReclamationDto(r.getId(), r.getLogement().getId(), Outils.logement(r.getLogement()), Outils.nom(r.getAuteur()),
                Outils.nom(r.getLogement().getBien().getProprietaire()), r.getCategorie(), r.getObjet(), r.getDescription(),
                Boolean.TRUE.equals(r.getUrgente()), r.getStatut(), r.getCreeeLe(), r.getMiseAJourLe(), im, litige.isEmpty() ? null : litige.get(0));
    }

    public List<ReclamationDto> reclamations(long utilisateur, Role role) {
        String q = role == Role.PROPRIETAIRE ? "select r from Reclamation r where r.logement.bien.proprietaire.id = :u order by r.creeeLe desc"
                : "select r from Reclamation r where r.auteur.id = :u order by r.creeeLe desc";
        return em.createQuery(q, Reclamation.class).setParameter("u", utilisateur).getResultList().stream().map(r -> dto(r, false)).toList();
    }

    public ReclamationDto reclamation(long utilisateur, long id, boolean images) { return dto(reclamation(utilisateur, id), images); }

    @Transactional
    public ReclamationDto creerReclamation(long locataire, ReclamationSaisie s) {
        Logement l = Outils.trouver(em, Logement.class, s.logementId());
        Outils.verifier(locataireDu(locataire, l));
        if (s.categorie() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "categorie");
        List<String> images = s.images() == null ? List.of() : s.images();
        if (images.size() > parametres.entier("reclamation_images_max", 3)) throw new ExceptionMetier(CodeErreur.TROP_DE_FICHIERS);
        Reclamation r = new Reclamation();
        r.setLogement(l);
        r.setAuteur(em.getReference(Utilisateur.class, locataire));
        r.setCategorie(s.categorie());
        r.setObjet(Validation.texte(s.objet(), "objet", 120));
        r.setDescription(Validation.texte(s.description(), "description", 4000));
        r.setUrgente(s.urgente());
        r.setStatut(StatutReclamation.ENVOYEE);
        r.setCreeeLe(OffsetDateTime.now());
        r.setMiseAJourLe(OffsetDateTime.now());
        em.persist(r);
        em.flush();
        int ordre = 1;
        for (String donnees : images) {
            ImageReclamation i = new ImageReclamation();
            i.setReclamation(r);
            i.setOrdre(ordre++);
            i.setCheminFichier(Fichiers.enregistrer("reclamations/" + r.getId(), donnees, parametres.entier("photo_taille_max_mo", 2), false));
            em.persist(i);
        }
        notifications.notifier(l.getBien().getProprietaire().getId(), "RECLAMATION",
                (s.urgente() ? "Réclamation urgente : " : "Nouvelle réclamation : ") + r.getObjet() + " (" + Outils.logement(l) + ").", "RECLAMATION", r.getId());
        journal.tracer(locataire, "LOCATAIRE", "RECLAMATION_CREEE", "RECLAMATION", r.getId(), r.getObjet());
        em.flush();
        return dto(r, true);
    }

    @Transactional
    public ReclamationDto changerStatut(long utilisateur, Role role, long id, StatutDemandeChangement d) {
        Reclamation r = reclamation(utilisateur, id);
        StatutReclamation s;
        try { s = StatutReclamation.valueOf(d.statut()); } catch (RuntimeException e) { throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "statut"); }
        boolean proprietaire = r.getLogement().getBien().getProprietaire().getId() == utilisateur;
        Set<StatutReclamation> permis = proprietaire ? Set.of(StatutReclamation.VUE, StatutReclamation.EN_COURS, StatutReclamation.RESOLUE)
                : Set.of(StatutReclamation.CLOTUREE, StatutReclamation.ROUVERTE);
        Outils.verifier(permis.contains(s));
        Outils.etat(r.getStatut() != StatutReclamation.CLOTUREE && r.getStatut() != StatutReclamation.EN_LITIGE);
        r.setStatut(s);
        r.setMiseAJourLe(OffsetDateTime.now());
        long autre = proprietaire ? r.getAuteur().getId() : r.getLogement().getBien().getProprietaire().getId();
        String texte = d.texte() == null || d.texte().isBlank() ? "" : " « " + Outils.page(List.of(d.texte().trim()), 1).get(0) + " »";
        String phrase = "Réclamation « " + r.getObjet() + " » : " + libelle(s) + "." + texte;
        notifications.notifier(autre, "RECLAMATION", phrase.length() > 255 ? phrase.substring(0, 252) + "..." : phrase, "RECLAMATION", r.getId());
        journal.tracer(utilisateur, role.name(), "RECLAMATION_MAJ", "RECLAMATION", r.getId(), s.name());
        return dto(r, true);
    }

    public static String libelle(StatutReclamation s) {
        return switch (s) {
            case ENVOYEE -> "envoyée"; case VUE -> "vue par le propriétaire"; case EN_COURS -> "en cours de traitement"; case RESOLUE -> "résolue";
            case CLOTUREE -> "clôturée"; case ROUVERTE -> "rouverte"; case EN_LITIGE -> "transformée en litige";
        };
    }

    private boolean partieDu(long utilisateur, Litige l) {
        return l.getLogement().getBien().getProprietaire().getId() == utilisateur || l.getOuvertPar().getId() == utilisateur
                || locataireDu(utilisateur, l.getLogement());
    }

    private LitigeDto dto(Litige l, long utilisateur, boolean messages) {
        Logement lg = l.getLogement();
        List<Contrat> c = em.createQuery("select c from Contrat c where c.logement.id = :l order by c.id desc", Contrat.class)
                .setParameter("l", lg.getId()).setMaxResults(1).getResultList();
        String locataire = c.isEmpty() ? (l.getOuvertPar().getRole() == Role.LOCATAIRE ? Outils.nom(l.getOuvertPar()) : null) : Outils.nom(c.get(0).getLocataire());
        List<MessageDto> m = messages ? em.createQuery("select m from MessageLitige m where m.litige.id = :l order by m.envoyeLe", MessageLitige.class)
                .setParameter("l", l.getId()).getResultList().stream()
                .map(x -> new MessageDto(x.getId(), x.getAuteur() != null && x.getAuteur().getId() == utilisateur,
                        x.getAuteur() == null ? "Médiateur IMMOConnect" : Outils.nom(x.getAuteur()), x.getContenu(), x.getEnvoyeLe(), x.getAuteur() == null))
                .toList() : List.of();
        return new LitigeDto(l.getId(), l.getReference(), lg.getId(), Outils.logement(lg), Outils.nom(l.getOuvertPar()), Outils.nom(lg.getBien().getProprietaire()),
                locataire, l.getMotif(), l.getStatut(), null, l.getOuvertLe(), l.getClosLe(), l.getReclamation() == null ? null : l.getReclamation().getId(), m);
    }

    public List<LitigeDto> litiges(long utilisateur) {
        return em.createQuery("select l from Litige l order by l.ouvertLe desc", Litige.class).getResultList().stream()
                .filter(l -> partieDu(utilisateur, l)).map(l -> dto(l, utilisateur, false)).toList();
    }

    public LitigeDto litige(long utilisateur, long id) {
        Litige l = Outils.trouver(em, Litige.class, id);
        Outils.verifier(partieDu(utilisateur, l));
        return dto(l, utilisateur, true);
    }

    @Transactional
    public LitigeDto ouvrirLitige(long utilisateur, Role role, LitigeSaisie s) {
        Reclamation r = null;
        Logement lg;
        if (s.reclamationId() != null) {
            r = reclamation(utilisateur, s.reclamationId());
            Outils.etat(r.getStatut() != StatutReclamation.EN_LITIGE);
            lg = r.getLogement();
        } else {
            if (s.logementId() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "logement");
            lg = Outils.trouver(em, Logement.class, s.logementId());
            Outils.verifier(lg.getBien().getProprietaire().getId() == utilisateur || locataireDu(utilisateur, lg));
        }
        Litige l = new Litige();
        l.setReference(Outils.numero(em, "Litige", "reference", "LIT-", 4));
        l.setReclamation(r);
        l.setLogement(lg);
        l.setOuvertPar(em.getReference(Utilisateur.class, utilisateur));
        l.setMotif(Validation.texte(s.motif(), "motif", 160));
        l.setStatut(StatutLitige.OUVERT);
        l.setOuvertLe(OffsetDateTime.now());
        em.persist(l);
        em.flush();
        if (r != null) { r.setStatut(StatutReclamation.EN_LITIGE); r.setMiseAJourLe(OffsetDateTime.now()); }
        long proprietaire = lg.getBien().getProprietaire().getId();
        if (proprietaire != utilisateur) notifications.notifier(proprietaire, "LITIGE", "Un litige a été ouvert pour " + Outils.logement(lg) + ".", "LITIGE", l.getId());
        else {
            List<Contrat> c = em.createQuery("select c from Contrat c where c.logement.id = :l order by c.id desc", Contrat.class).setParameter("l", lg.getId()).setMaxResults(1).getResultList();
            if (!c.isEmpty()) notifications.notifier(c.get(0).getLocataire().getId(), "LITIGE", "Un litige a été ouvert pour " + Outils.logement(lg) + ".", "LITIGE", l.getId());
        }
        journal.tracer(utilisateur, role.name(), "LITIGE_OUVERT", "LITIGE", l.getId(), l.getReference() + " · " + l.getMotif());
        em.flush();
        return dto(l, utilisateur, true);
    }

    @Transactional
    public LitigeDto messageLitige(long utilisateur, long id, String texte) {
        Litige l = Outils.trouver(em, Litige.class, id);
        Outils.verifier(partieDu(utilisateur, l));
        Outils.etat(l.getStatut() == StatutLitige.OUVERT || l.getStatut() == StatutLitige.EN_MEDIATION);
        MessageLitige m = new MessageLitige();
        m.setLitige(l);
        m.setAuteur(em.getReference(Utilisateur.class, utilisateur));
        m.setContenu(message(texte));
        m.setEnvoyeLe(OffsetDateTime.now());
        em.persist(m);
        em.flush();
        return dto(l, utilisateur, true);
    }

    private DemandeScDto dto(DemandeServiceClient d, long utilisateur, boolean messages) {
        List<MessageDto> m = messages ? em.createQuery("select m from MessageServiceClient m where m.demande.id = :d order by m.envoyeLe", MessageServiceClient.class)
                .setParameter("d", d.getId()).getResultList().stream()
                .map(x -> new MessageDto(x.getId(), x.getAuteur() != null && x.getAuteur().getId() == utilisateur,
                        x.getAuteur() == null ? "Service client IMMOConnect" : Outils.nom(x.getAuteur()), x.getContenu(), x.getEnvoyeLe(), x.getAuteur() == null))
                .toList() : List.of();
        return new DemandeScDto(d.getId(), d.getNumero(), d.getSujet(), d.getStatut(), d.getCreeeLe(), d.getCloseLe(), Outils.nom(d.getUtilisateur()),
                d.getUtilisateur().getTelephone(), m);
    }

    public List<DemandeScDto> demandes(long utilisateur) {
        return em.createQuery("select d from DemandeServiceClient d where d.utilisateur.id = :u order by d.creeeLe desc", DemandeServiceClient.class)
                .setParameter("u", utilisateur).getResultList().stream().map(d -> dto(d, utilisateur, false)).toList();
    }

    public DemandeScDto demande(long utilisateur, long id) {
        DemandeServiceClient d = Outils.trouver(em, DemandeServiceClient.class, id);
        Outils.verifier(d.getUtilisateur().getId() == utilisateur);
        return dto(d, utilisateur, true);
    }

    @Transactional
    public DemandeScDto creerDemande(long utilisateur, Role role, DemandeScSaisie s) {
        DemandeServiceClient d = new DemandeServiceClient();
        d.setNumero(Outils.numero(em, "DemandeServiceClient", "numero", "SC-", 4));
        d.setUtilisateur(em.getReference(Utilisateur.class, utilisateur));
        d.setSujet(Validation.texte(s.sujet(), "sujet", 120));
        d.setStatut(StatutDemande.EN_ATTENTE);
        d.setCreeeLe(OffsetDateTime.now());
        em.persist(d);
        em.flush();
        MessageServiceClient m = new MessageServiceClient();
        m.setDemande(d);
        m.setAuteur(em.getReference(Utilisateur.class, utilisateur));
        m.setContenu(message(s.message()));
        m.setEnvoyeLe(OffsetDateTime.now());
        em.persist(m);
        journal.tracer(utilisateur, role.name(), "DEMANDE_SERVICE_CLIENT", "DEMANDE", d.getId(), d.getNumero() + " · " + d.getSujet());
        em.flush();
        em.refresh(d);
        return dto(d, utilisateur, true);
    }

    @Transactional
    public DemandeScDto messageDemande(long utilisateur, long id, String texte) {
        DemandeServiceClient d = Outils.trouver(em, DemandeServiceClient.class, id);
        Outils.verifier(d.getUtilisateur().getId() == utilisateur);
        Outils.etat(d.getStatut() != StatutDemande.CLOSE);
        MessageServiceClient m = new MessageServiceClient();
        m.setDemande(d);
        m.setAuteur(em.getReference(Utilisateur.class, utilisateur));
        m.setContenu(message(texte));
        m.setEnvoyeLe(OffsetDateTime.now());
        em.persist(m);
        em.flush();
        return dto(d, utilisateur, true);
    }

    public List<PieceDto> pieces(long utilisateur) {
        return em.createQuery("select p from PieceAdministrative p where p.utilisateur.id = :u order by p.deposeeLe desc", PieceAdministrative.class)
                .setParameter("u", utilisateur).getResultList().stream().map(EchangeService::piece).toList();
    }

    static PieceDto piece(PieceAdministrative p) {
        Utilisateur u = p.getUtilisateur();
        return new PieceDto(p.getId(), u.getId(), Outils.nom(u), u.getRole(), u.getTelephone(), p.getTypePiece(), p.getNumeroPiece(), p.getDateExpiration(),
                p.getStatut(), p.getMotifRefus(), p.getDeposeeLe(), p.getBien() == null ? null : p.getBien().getId(), p.getBien() == null ? null : p.getBien().getNom(),
                p.getVerifieeLe());
    }

    @Transactional
    public PieceDto deposer(long utilisateur, Role role, PieceSaisie s) {
        if (s.type() == null) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "type");
        String numero = Outils.texteFacultatif(s.numero(), "numero", 50);
        if (numero != null && em.createQuery("select count(p) from PieceAdministrative p where p.typePiece = :t and p.numeroPiece = :n", Long.class)
                .setParameter("t", s.type()).setParameter("n", numero).getSingleResult() > 0) throw new ExceptionMetier(CodeErreur.NOM_DEJA_UTILISE, "numero");
        Bien b = null;
        if (s.bienId() != null) {
            b = Outils.trouver(em, Bien.class, s.bienId());
            Outils.verifier(b.getProprietaire().getId() == utilisateur);
        }
        PieceAdministrative p = new PieceAdministrative();
        p.setUtilisateur(em.getReference(Utilisateur.class, utilisateur));
        p.setBien(b);
        p.setTypePiece(s.type());
        p.setNumeroPiece(numero);
        p.setDateExpiration(s.dateExpiration());
        p.setCheminFichier(Fichiers.enregistrer("pieces/" + utilisateur, s.donnees(), 2, true));
        p.setStatut(StatutPiece.DEPOSEE);
        p.setDeposeeLe(OffsetDateTime.now());
        em.persist(p);
        journal.tracer(utilisateur, role.name(), "PIECE_DEPOSEE", "PIECE", null, s.type().name());
        em.flush();
        em.refresh(p);
        return piece(p);
    }
}
