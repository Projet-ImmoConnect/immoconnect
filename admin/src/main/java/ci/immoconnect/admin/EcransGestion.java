package ci.immoconnect.admin;

import ci.immoconnect.client.ecrans.espace.Ui;
import ci.immoconnect.client.services.Session;
import ci.immoconnect.client.ui.Composants.Statut;
import ci.immoconnect.client.ui.Composants.TypeBouton;
import ci.immoconnect.client.ui.Composants;
import ci.immoconnect.client.ui.FenetreConfirmation;
import ci.immoconnect.client.ui.Gabarit;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

final class EcransGestion {
    static final Map<String, String> ACTIONS = new LinkedHashMap<>();
    static final Map<String, String> ACTIONS_ADMIN = new LinkedHashMap<>();
    static {
        String[][] a = {{"INSCRIPTION", "Nouvelle inscription"}, {"COMPTE_VERIFIE", "Téléphone vérifié"}, {"CONNEXION", "Connexion"},
                {"CONNEXION_ECHOUEE", "Connexion échouée"}, {"CONNEXION_BLOQUEE", "Compte verrouillé (trop d’essais)"}, {"DECONNEXION", "Déconnexion"},
                {"MOT_DE_PASSE_CHANGE", "Mot de passe changé"}, {"MOT_DE_PASSE_REINITIALISE", "Mot de passe réinitialisé"}, {"PROFIL_MODIFIE", "Profil modifié"},
                {"BIEN_PUBLIE", "Bien publié"}, {"BIEN_RETIRE", "Bien retiré"}, {"LOGEMENT_AJOUTE", "Logement ajouté"}, {"LOGEMENT_MODIFIE", "Logement modifié"},
                {"CODE_CREE", "Code d’invitation créé"}, {"CODE_ANNULE", "Code d’invitation annulé"}, {"CODE_UTILISE", "Code saisi par un locataire"},
                {"LOCATAIRE_CONFIRME", "Locataire confirmé"}, {"LOCATAIRE_REFUSE", "Locataire refusé"}, {"CONTRAT_PROPOSE", "Contrat proposé"},
                {"CONTRAT_ACCEPTE", "Contrat accepté"}, {"CONTRAT_REFUSE", "Contrat refusé"}, {"CONTRAT_RESILIE", "Contrat résilié"},
                {"PAIEMENT_VALIDE", "Paiement validé"}, {"PAIEMENT_ECHOUE", "Paiement échoué"}, {"RECLAMATION_CREEE", "Réclamation envoyée"},
                {"RECLAMATION_MAJ", "Réclamation mise à jour"}, {"LITIGE_OUVERT", "Litige ouvert"}, {"PIECE_DEPOSEE", "Pièce déposée"},
                {"ABONNEMENT_SOUSCRIT", "Abonnement souscrit"}, {"COMPTE_RECEPTION_MODIFIE", "Compte de réception modifié"},
                {"DEMANDE_SERVICE_CLIENT", "Demande au service client"}, {"COMPTE_SUPPRIME", "Compte supprimé"}};
        for (String[] x : a) ACTIONS.put(x[0], x[1]);
        String[][] b = {{"ADMINISTRATEUR_CREE", "Administrateur ajouté"}, {"ADMINISTRATEUR_SUSPENDU", "Administrateur suspendu"},
                {"ADMINISTRATEUR_REACTIVE", "Administrateur réactivé"}, {"MOT_DE_PASSE_PROVISOIRE_DONNE", "Mot de passe provisoire donné"},
                {"UTILISATEUR_SUSPENDU", "Compte utilisateur suspendu"}, {"UTILISATEUR_REACTIVE", "Compte utilisateur réactivé"},
                {"UTILISATEUR_DEVERROUILLE", "Compte utilisateur déverrouillé"}, {"PIECE_VALIDEE", "Pièce vérifiée"}, {"PIECE_REFUSEE", "Pièce refusée"},
                {"ABONNEMENT_SUSPENDU", "Abonnement suspendu"}, {"ABONNEMENT_RETABLI", "Abonnement rétabli"}, {"PLAN_CREE", "Plan créé"},
                {"PLAN_MODIFIE", "Plan modifié"}, {"LITIGE_MESSAGE", "Message de médiation"}, {"LITIGE_EN_MEDIATION", "Litige pris en médiation"},
                {"LITIGE_RESOLU_AMIABLE", "Litige résolu à l’amiable"}, {"LITIGE_CLOS", "Litige clos"}, {"LITIGE_SANS_ACCORD", "Litige clos sans accord"},
                {"LITIGE_OUVERT", "Litige rouvert"}, {"DEMANDE_REPONSE", "Réponse au service client"}, {"DEMANDE_CLOSE", "Demande au service client close"},
                {"PARAMETRE_MODIFIE", "Paramètre modifié"}};
        for (String[] x : b) ACTIONS_ADMIN.put(x[0], x[1]);
    }

    static String libelleActionAdmin(String action) {
        String l = ACTIONS_ADMIN.get(action);
        if (l == null) l = ACTIONS.get(action);
        if (l != null) return l;
        String t = action.replace('_', ' ').toLowerCase();
        return t.isEmpty() ? t : Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    static String libelleAction(String action) { return ACTIONS.getOrDefault(action, action); }

    private final Gabarit g;
    private final Runnable versConnexion;
    private final Runnable equipe;

    EcransGestion(Gabarit g, Runnable versConnexion, Runnable equipe) {
        this.g = g;
        this.versConnexion = versConnexion;
        this.equipe = equipe;
    }

    private <T> void charger(String titre, Supplier<T> travail, Function<T, Parent> ecran) {
        Ui.charger(g, titre, travail, ecran, () -> { if (!Session.ouverte()) versConnexion.run(); });
    }

    private static String role(Role r) { return r == Role.LOCATAIRE ? "Locataire" : "Propriétaire"; }

    void utilisateurs() { utilisateurs(null, null, ""); }

    private void utilisateurs(Role role, StatutCompte statut, String recherche) {
        charger("Utilisateurs", () -> ServiceAdministration.utilisateurs(role == null ? null : role.name(), statut == null ? null : statut.name(), recherche),
                l -> ecranUtilisateurs(l, role, statut, recherche));
    }

    private Parent ecranUtilisateurs(List<UtilisateurAdminDto> l, Role role, StatutCompte statut, String recherche) {
        ComboBox<Role> r = Ui.liste("Tous les profils", List.of(Role.PROPRIETAIRE, Role.LOCATAIRE), EcransGestion::role);
        r.setValue(role);
        ComboBox<StatutCompte> s = Ui.liste("Tous les statuts", List.of(StatutCompte.values()), x -> switch (x) {
            case CREE -> "Non vérifié"; case ACTIF -> "Actif"; case SUSPENDU -> "Suspendu"; case SUPPRIME -> "Supprimé"; });
        s.setValue(statut);
        TextField t = Ui.saisie("Nom ou téléphone");
        t.setText(recherche);
        Button filtrer = Composants.bouton("Filtrer", TypeBouton.PRINCIPAL, "search");
        filtrer.setOnAction(e -> utilisateurs(r.getValue(), s.getValue(), t.getText()));
        t.setOnAction(e -> filtrer.fire());
        Button tout = Composants.bouton("Effacer", TypeBouton.SECONDAIRE);
        tout.setOnAction(e -> utilisateurs());
        r.setPrefWidth(220);
        s.setPrefWidth(220);
        t.setPrefWidth(300);
        List<HBox> lignes = l.stream().map(u -> Ui.ligneCliquable(u.role() == Role.LOCATAIRE ? "key" : "building", u.prenom() + " " + u.nom(),
                role(u.role()) + " · " + Ui.tel(u.telephone()) + " · inscrit le " + Ui.date(u.inscritLe()),
                Ui.rangee(u.pieceExaminee() ? Composants.badge("Pièce vérifiée", Statut.PAYE) : Composants.legende(""), Ui.badge(u.statut())),
                () -> utilisateur(u.id()))).toList();
        return new VBox(24, Composants.titre("Utilisateurs", l.size() + " résultat(s)"), Ui.rangee(r, s, t, filtrer, tout),
                lignes.isEmpty() ? Ui.vide("users", "Aucun utilisateur", "Aucun compte ne correspond à ces filtres.") : Ui.liste(lignes));
    }

    void utilisateur(long id) { charger("Utilisateur", () -> ServiceAdministration.utilisateur(id), this::ecranUtilisateur); }

    private Parent ecranUtilisateur(UtilisateurDetailAdmin d) {
        UtilisateurAdminDto u = d.utilisateur();
        Label message = Ui.ligneErreur();
        VBox infos = Composants.lignesInfos(200, new Object[][] {
                {"Statut", Ui.badge(u.statut())}, {"Profil", role(u.role())}, {"Téléphone", Ui.tel(u.telephone())},
                {"E-mail", u.email() == null ? "—" : u.email()}, {"Inscrit le", Ui.dateHeure(u.inscritLe())},
                {"Dernière connexion", u.derniereConnexion() == null ? "Jamais" : Ui.dateHeure(u.derniereConnexion())},
                {"Pièce d’identité", u.pieceExaminee() ? Composants.badge("Vérifiée", Statut.PAYE) : Composants.badge("Non vérifiée", Statut.ATTENTE)},
                {"Essais échoués", u.tentativesEchouees() + (u.verrouilleJusquA() != null ? " · verrouillé jusqu’au " + Ui.dateHeure(u.verrouilleJusquA()) : "")},
                {"Biens · contrats", u.biens() + " · " + u.contrats()}});
        HBox actions = Ui.rangee();
        if (u.statut() == StatutCompte.SUSPENDU) {
            Button reactiver = Composants.bouton("Réactiver le compte", TypeBouton.PRINCIPAL, "check");
            reactiver.setOnAction(e -> Ui.agir(reactiver, message, () -> ServiceAdministration.reactiverUtilisateur(u.id()), x -> utilisateur(u.id())));
            actions.getChildren().add(reactiver);
        } else if (u.statut() != StatutCompte.SUPPRIME) {
            Button suspendre = Composants.bouton("Suspendre le compte", TypeBouton.DANGER_CONTOUR);
            suspendre.setOnAction(e -> {
                FenetreConfirmation f = new FenetreConfirmation("Suspendre " + u.prenom() + " " + u.nom() + " ?")
                        .avertissement("Il ne pourra plus se connecter tant que le compte est suspendu.").boutonConfirmer("Suspendre", null);
                f.surConfirmer(() -> Ui.agir(suspendre, message, () -> ServiceAdministration.suspendreUtilisateur(u.id()), x -> utilisateur(u.id())));
                g.confirmer(f);
            });
            actions.getChildren().add(suspendre);
        }
        if (u.tentativesEchouees() > 0 || u.verrouilleJusquA() != null) {
            Button deverrouiller = Composants.bouton("Déverrouiller", TypeBouton.SECONDAIRE, "lock");
            deverrouiller.setOnAction(e -> Ui.agir(deverrouiller, message, () -> ServiceAdministration.deverrouiller(u.id()), x -> utilisateur(u.id())));
            actions.getChildren().add(deverrouiller);
        }
        List<HBox> pieces = d.pieces().stream().map(p -> Ui.ligneCliquable("filecheck", Ui.libelle(p.type()), "Déposée le " + Ui.date(p.deposeeLe()),
                Ui.badge(p.statut()), () -> piece(p.id()))).toList();
        List<HBox> activite = d.activite().stream().map(j -> Composants.ligneListe("clock", libelleAction(j.action()),
                j.detail() == null ? "" : j.detail(), Composants.legende(Ui.dateHeure(j.dateHeure())))).toList();
        List<HBox> biens = d.biens().stream().map(b -> Composants.ligneListe(Ui.icone(b.type()), b.nom(), b.commune() + " · " + b.occupes() + " / " + b.logements() + " occupé(s)",
                Ui.badge(b.statut()))).toList();
        List<HBox> contrats = d.contrats().stream().map(k -> Composants.ligneListe("filecheck", k.numero() + " · " + k.bien() + " · " + k.logement(),
                k.proprietaire() + " → " + k.locataire() + " · " + Ui.m(k.loyerFcfa()), Ui.badge(k.statut()))).toList();
        VBox gauche = Ui.colonne(520, Ui.carte(infos), actions, message, Composants.titreSection("Pièces"),
                pieces.isEmpty() ? Composants.texte("Aucune pièce déposée.") : Ui.liste(pieces));
        VBox droite = Ui.colonne(640);
        if (!biens.isEmpty()) droite.getChildren().addAll(Composants.titreSection("Biens"), Ui.liste(biens));
        if (!contrats.isEmpty()) droite.getChildren().addAll(Composants.titreSection("Contrats"), Ui.liste(contrats));
        droite.getChildren().addAll(Composants.titreSection("Activité récente"), activite.isEmpty() ? Composants.texte("Aucune activité.") : Ui.liste(activite));
        return new VBox(20, Ui.retour("Utilisateurs", this::utilisateurs), Composants.titre(u.prenom() + " " + u.nom(), role(u.role())), new HBox(28, gauche, droite));
    }

    void pieces() { pieces(false); }

    private void pieces(boolean toutes) {
        charger("Pièces", () -> ServiceAdministration.pieces(toutes), l -> {
            ToggleGroup onglets = new ToggleGroup();
            HBox barre = Composants.barreOnglets(onglets, "À vérifier", "Toutes les pièces");
            if (toutes) onglets.getToggles().get(1).setSelected(true);
            onglets.selectedToggleProperty().addListener((o, a, n) -> { if (n != null) pieces("Toutes les pièces".equals(n.getUserData())); });
            List<HBox> lignes = l.stream().map(p -> Ui.ligneCliquable("filecheck", Ui.libelle(p.type()) + " · " + p.utilisateur(),
                    role(p.role()) + " · " + Ui.tel(p.telephone()) + " · déposée le " + Ui.dateHeure(p.deposeeLe()) + (p.bien() == null ? "" : " · " + p.bien()),
                    Ui.badge(p.statut()), () -> piece(p.id()))).toList();
            return new VBox(24, Composants.titre("Pièces", toutes ? "Toutes les pièces déposées." : "File d’attente : de la plus ancienne à la plus récente."), barre,
                    lignes.isEmpty() ? Ui.vide("filecheck", toutes ? "Aucune pièce" : "Rien à vérifier", "Les pièces déposées par les utilisateurs apparaîtront ici.") : Ui.liste(lignes));
        });
    }

    void piece(long id) {
        charger("Pièce", () -> new DonneesPiece(ServiceAdministration.piece(id), ServiceAdministration.fichierPiece(id)),
                d -> ecranPiece(d.piece(), d.fichier()));
    }

    private record DonneesPiece(PieceDto piece, FichierDto fichier) { }

    private Parent ecranPiece(PieceDto p, FichierDto f) {
        Label message = Ui.ligneErreur();
        VBox infos = Composants.lignesInfos(200, new Object[][] {
                {"Statut", Ui.badge(p.statut())}, {"Type", Ui.libelle(p.type())}, {"Numéro", p.numero() == null ? "—" : p.numero()},
                {"Expire le", p.dateExpiration() == null ? "—" : Ui.date(p.dateExpiration())}, {"Utilisateur", p.utilisateur() + " · " + role(p.role())},
                {"Téléphone", Ui.tel(p.telephone())}, {"Bien", p.bien() == null ? "—" : p.bien()}, {"Déposée le", Ui.dateHeure(p.deposeeLe())},
                {"Motif du refus", p.motifRefus() == null ? "—" : p.motifRefus()}});
        Node apercu;
        if (f == null || f.donnees() == null) {
            apercu = Composants.bandeau("Le fichier est enregistré sur l’ordinateur qui a reçu le dépôt : il n’est pas disponible ici.", true);
        } else if (f.nom().toLowerCase().endsWith(".pdf")) {
            apercu = new VBox(12, Composants.zoneImage(460, 300, "file", "Document PDF"), Ui.boutonPdf("Ouvrir le PDF", () -> f, message));
        } else {
            ImageView v = new ImageView(Ui.image(f.donnees()));
            v.setPreserveRatio(true);
            v.setFitWidth(560);
            v.setFitHeight(420);
            apercu = v;
        }
        HBox actions = Ui.rangee();
        if (p.statut() == StatutPiece.DEPOSEE || p.statut() == StatutPiece.EN_VERIFICATION) {
            TextField motif = Ui.saisie("Motif du refus (obligatoire pour refuser)");
            motif.setPrefWidth(360);
            Button refuser = Composants.bouton("Refuser", TypeBouton.DANGER_CONTOUR);
            refuser.setOnAction(e -> {
                if (motif.getText().isBlank()) { Ui.montrer(message, "Indiquez le motif du refus : il sera envoyé à l’utilisateur."); return; }
                Ui.agir(refuser, message, () -> ServiceAdministration.refuserPiece(p.id(), motif.getText()), x -> piece(p.id()));
            });
            Button valider = Composants.bouton("Valider la pièce", TypeBouton.PRINCIPAL, "check");
            valider.setOnAction(e -> Ui.agir(valider, message, () -> ServiceAdministration.validerPiece(p.id()), x -> piece(p.id())));
            actions.getChildren().addAll(motif, refuser, valider);
        }
        Button profil = Composants.bouton("Voir l’utilisateur", TypeBouton.SECONDAIRE, "user");
        profil.setOnAction(e -> utilisateur(p.utilisateurId()));
        return new VBox(20, Ui.retour("Pièces", this::pieces), Composants.titre("Vérifier une pièce", Ui.libelle(p.type()) + " · " + p.utilisateur()),
                new HBox(28, Ui.colonne(600, Ui.carte(apercu)), Ui.colonne(520, Ui.carte(infos), profil)), actions, message);
    }

    void journal() { journal(null, 0); }

    private void journal(String action, int page) {
        charger("Journal d’activité", () -> ServiceAdministration.journal(action, page), l -> {
            List<String> actions = new ArrayList<>(ACTIONS.keySet());
            ComboBox<String> filtre = Ui.liste("Toutes les actions", actions, EcransGestion::libelleAction);
            filtre.setValue(action);
            filtre.setPrefWidth(320);
            filtre.valueProperty().addListener((o, a, n) -> journal(n, 0));
            Button tout = Composants.bouton("Toutes", TypeBouton.SECONDAIRE);
            tout.setOnAction(e -> journal(null, 0));
            List<HBox> lignes = l.stream().map(j -> Composants.ligneListe("clock", libelleAction(j.action()),
                    (j.utilisateur() == null ? "Système" : j.utilisateur()) + (j.role() == null ? "" : " · " + j.role().toLowerCase())
                            + (j.detail() == null ? "" : " · " + j.detail()), Composants.legende(Ui.dateHeure(j.dateHeure())))).toList();
            Button recent = Composants.bouton("Plus récent", TypeBouton.SECONDAIRE);
            recent.setDisable(page == 0);
            recent.setOnAction(e -> journal(action, page - 1));
            Button ancien = Composants.bouton("Plus ancien", TypeBouton.SECONDAIRE);
            ancien.setDisable(l.size() < 50);
            ancien.setOnAction(e -> journal(action, page + 1));
            return new VBox(24, Composants.titre("Journal d’activité", "Tout ce qui se passe sur la plateforme, du plus récent au plus ancien. Rien n’est effacé."),
                    Ui.rangee(filtre, tout), lignes.isEmpty() ? Ui.vide("list", "Aucune activité", "Rien pour ce filtre.") : Ui.liste(lignes),
                    Ui.rangee(recent, Composants.legende("Page " + (page + 1)), ancien));
        });
    }

    VBox rubriques() {
        List<HBox> l = List.of(
                Ui.ligneCliquable("building", "Biens et logements", "Consultation de tous les biens publiés", null, this::biens),
                Ui.ligneCliquable("filecheck", "Contrats et paiements", "Consultation des contrats et des paiements", null, this::contratsPaiements),
                Ui.ligneCliquable("star", "Abonnements", "Abonnements des propriétaires", null, this::abonnements),
                Ui.ligneCliquable("settings", "Plans d’abonnement", "Créer et modifier les plans", null, this::plans),
                Ui.ligneCliquable("shield", "Litiges", "Médiation entre propriétaires et locataires", null, this::litiges),
                Ui.ligneCliquable("help", "Service client", "Demandes des utilisateurs et réponses", null, this::demandes),
                Ui.ligneCliquable("lock", "Sécurité", "Connexions échouées, comptes verrouillés, actions des administrateurs", null, this::securite),
                Ui.ligneCliquable("settings", "Paramètres de la plateforme", "Durées, limites, mode de paiement", null, this::parametres),
                Ui.ligneCliquable("users", "Équipe d’administration", "Créer et gérer les administrateurs", null, equipe));
        return new VBox(12, Composants.titreSection("Rubriques"), Ui.liste(l));
    }

    void biens() {
        charger("Biens et logements", ServiceAdministration::biens, l -> {
            List<HBox> lignes = l.stream().map(b -> Composants.ligneListe(Ui.icone(b.type()), b.nom() + " · " + b.proprietaire(),
                    Ui.libelle(b.type()) + " · " + b.commune() + (b.quartier() == null ? "" : ", " + b.quartier()) + " · " + b.occupes() + " / " + b.logements()
                            + " logement(s) occupé(s)" + (b.publieLe() == null ? "" : " · publié le " + Ui.date(b.publieLe())),
                    Ui.rangee(b.proprieteExaminee() ? Composants.badge("Titre vérifié", Statut.PAYE) : Composants.legende(""), Ui.badge(b.statut())))).toList();
            long logements = l.stream().mapToLong(BienResume::logements).sum(), occupes = l.stream().mapToLong(BienResume::occupes).sum();
            return new VBox(24, Composants.titre("Biens et logements", "Consultation seule · " + l.size() + " bien(s), " + logements + " logement(s), " + occupes + " occupé(s)."),
                    lignes.isEmpty() ? Ui.vide("building", "Aucun bien", "Les biens publiés par les propriétaires apparaîtront ici.") : Ui.liste(lignes));
        });
    }

    private record DonneesContratsPaiements(List<ContratDto> contrats, List<PaiementDto> paiements) { }

    void contratsPaiements() {
        charger("Contrats et paiements", () -> new DonneesContratsPaiements(ServiceAdministration.contrats(), ServiceAdministration.paiements()), d -> {
            List<ContratDto> contrats = d.contrats();
            List<PaiementDto> paiements = d.paiements();
            ToggleGroup onglets = new ToggleGroup();
            HBox barre = Composants.barreOnglets(onglets, "Contrats", "Paiements");
            VBox zone = new VBox();
            Runnable afficher = () -> {
                boolean c = "Contrats".equals(onglets.getSelectedToggle().getUserData());
                List<HBox> lignes = c ? contrats.stream().map(k -> Composants.ligneListe("filecheck", k.numero() + " · " + k.bien() + " · " + k.logement(),
                                k.proprietaire() + " → " + k.locataire() + " · " + Ui.m(k.loyerFcfa()) + " / mois · début " + Ui.date(k.debut()), Ui.badge(k.statut()))).toList()
                        : paiements.stream().map(p -> Composants.ligneListe("banknote", p.reference() + " · " + Ui.m(p.montantFcfa()),
                                p.locataire() + " → " + p.proprietaire() + " · " + (p.type() == TypePaiement.LOYER ? Ui.periode(p.periode()) : "Caution") + " · "
                                        + Ui.libelle(p.operateur()) + " · " + Ui.dateHeure(p.initieLe()), Ui.badge(p.statut()))).toList();
                zone.getChildren().setAll(lignes.isEmpty() ? Ui.vide(c ? "filecheck" : "banknote", c ? "Aucun contrat" : "Aucun paiement", "Rien pour le moment.") : Ui.liste(lignes));
            };
            onglets.selectedToggleProperty().addListener((o, a, n) -> { if (n != null) afficher.run(); });
            afficher.run();
            long total = paiements.stream().filter(p -> p.statut() == StatutPaiement.VALIDE).mapToLong(p -> p.montantFcfa().longValue()).sum();
            return new VBox(24, Composants.titre("Contrats et paiements", "Consultation seule · " + contrats.size() + " contrat(s) · "
                    + Ui.m(BigDecimal.valueOf(total)) + " payés (simulés)."), barre, zone);
        });
    }

    void abonnements() {
        charger("Abonnements", ServiceAdministration::abonnements, l -> {
            Label message = Ui.ligneErreur();
            List<HBox> lignes = l.stream().map(a -> {
                HBox d = Ui.rangee(Ui.badge(a.statut()));
                if (a.statut() == StatutAbonnement.ACTIF || a.statut() == StatutAbonnement.ESSAI) {
                    Button s = Composants.bouton("Suspendre", TypeBouton.DANGER_CONTOUR);
                    s.setOnAction(e -> {
                        FenetreConfirmation f = new FenetreConfirmation("Suspendre l’abonnement de " + a.proprietaire() + " ?")
                                .avertissement("Le propriétaire repasse sur le plan Gratuit tant que l’abonnement est suspendu.").boutonConfirmer("Suspendre", null);
                        f.surConfirmer(() -> Ui.agir(s, message, () -> { ServiceAdministration.suspendreAbonnement(a.id()); return Boolean.TRUE; }, x -> abonnements()));
                        g.confirmer(f);
                    });
                    d.getChildren().add(s);
                } else if (a.statut() == StatutAbonnement.SUSPENDU) {
                    Button s = Composants.bouton("Rétablir", TypeBouton.SECONDAIRE);
                    s.setOnAction(e -> Ui.agir(s, message, () -> { ServiceAdministration.retablirAbonnement(a.id()); return Boolean.TRUE; }, x -> abonnements()));
                    d.getChildren().add(s);
                }
                return Composants.ligneListe("star", a.proprietaire() + " · plan " + a.plan(),
                        "Du " + Ui.date(a.debut()) + (a.fin() == null ? "" : " au " + Ui.date(a.fin())) + " · " + a.biensPublies() + " bien(s) publié(s)"
                                + (a.referencePaiement() == null ? "" : " · " + a.referencePaiement()), d);
            }).toList();
            return new VBox(24, Composants.titre("Abonnements", "Sans abonnement, un propriétaire est sur le plan Gratuit."), message,
                    lignes.isEmpty() ? Ui.vide("star", "Aucun abonnement", "Les abonnements souscrits par les propriétaires apparaîtront ici.") : Ui.liste(lignes));
        });
    }

    void plans() { charger("Plans d’abonnement", ServiceAdministration::plans, this::ecranPlans); }

    private Parent ecranPlans(List<PlanDto> plans) {
        VBox formulaire = new VBox();
        List<HBox> lignes = plans.stream().map(p -> {
            Button modifier = Composants.bouton("Modifier", TypeBouton.SECONDAIRE);
            modifier.setMinWidth(Region.USE_PREF_SIZE);
            modifier.setOnAction(e -> formulaire.getChildren().setAll(formulairePlan(p)));
            return Composants.ligneListe("star", p.nom(), (p.prixMensuelFcfa().signum() == 0 ? "Gratuit" : Ui.m(p.prixMensuelFcfa()) + " / mois") + " · "
                    + (p.biensMax() == null ? "biens illimités" : p.biensMax() + " bien(s)") + " · " + p.dureeMois() + " mois · " + p.abonnes() + " abonné(s)",
                    Ui.rangee(p.actif() ? Composants.badge("Proposé", Statut.PAYE) : Composants.badge("Retiré", Statut.REFUS), modifier));
        }).toList();
        formulaire.getChildren().setAll(formulairePlan(null));
        return new VBox(24, Composants.titre("Plans d’abonnement"), new HBox(28, Ui.colonne(640, Ui.liste(lignes)), Ui.colonne(480, formulaire)));
    }

    private VBox formulairePlan(PlanDto p) {
        TextField nom = Ui.saisie("Ex. : Premium");
        TextField biens = Ui.saisie("Vide = sans limite");
        TextField prix = Ui.saisie("FCFA par mois");
        TextField duree = Ui.saisie("En mois");
        CheckBox actif = new CheckBox("Proposé aux propriétaires");
        if (p != null) {
            nom.setText(p.nom()); biens.setText(p.biensMax() == null ? "" : String.valueOf(p.biensMax()));
            prix.setText(p.prixMensuelFcfa().toPlainString()); duree.setText(String.valueOf(p.dureeMois())); actif.setSelected(p.actif());
        } else { duree.setText("1"); actif.setSelected(true); }
        Label erreur = Ui.ligneErreur();
        Button enregistrer = Composants.bouton(p == null ? "Créer le plan" : "Enregistrer", TypeBouton.PRINCIPAL, "check");
        enregistrer.setOnAction(e -> {
            BigDecimal px = Ui.nombre(prix.getText());
            Integer d = Ui.entier(duree.getText());
            if (nom.getText().isBlank() || px == null || d == null) { Ui.montrer(erreur, "Indiquez le nom, le prix et la durée."); return; }
            Ui.agir(enregistrer, erreur, () -> ServiceAdministration.enregistrerPlan(p == null ? null : p.id(),
                    new PlanSaisie(nom.getText(), Ui.entier(biens.getText()), px, d, actif.isSelected())), l -> g.afficherEcran(ecranPlans(l)));
        });
        return Ui.carte(Composants.titreSection(p == null ? "Nouveau plan" : "Modifier « " + p.nom() + " »"), Composants.champ("Nom", nom, null, null),
                Composants.champ("Biens au plus", biens, null, null), Composants.champ("Prix mensuel (FCFA)", prix, "banknote", null),
                Composants.champ("Durée (mois)", duree, "calendar", null), actif, erreur, enregistrer);
    }

    void litiges() {
        charger("Litiges", ServiceAdministration::litiges, l -> {
            List<HBox> lignes = l.stream().map(x -> Ui.ligneCliquable("shield", x.reference() + " · " + x.motif(),
                    x.logement() + " · " + x.proprietaire() + (x.locataire() == null ? "" : " / " + x.locataire()) + " · ouvert le " + Ui.date(x.ouvertLe()),
                    Ui.badge(x.statut()), () -> litige(x.id()))).toList();
            return new VBox(24, Composants.titre("Litiges", "Vous êtes le médiateur : échangez avec les deux parties, puis clôturez."),
                    lignes.isEmpty() ? Ui.vide("shield", "Aucun litige", "Les litiges ouverts par les utilisateurs apparaîtront ici.") : Ui.liste(lignes));
        });
    }

    void litige(long id) { charger("Litige", () -> ServiceAdministration.litige(id), this::ecranLitige); }

    private Parent ecranLitige(LitigeDto l) {
        Label message = Ui.ligneErreur();
        VBox infos = Composants.lignesInfos(180, new Object[][] {
                {"Statut", Ui.badge(l.statut())}, {"Logement", l.logement()}, {"Propriétaire", l.proprietaire()},
                {"Locataire", l.locataire() == null ? "—" : l.locataire()}, {"Ouvert par", l.ouvertPar() + " · " + Ui.dateHeure(l.ouvertLe())},
                {"Clos le", l.closLe() == null ? "—" : Ui.dateHeure(l.closLe())}});
        VBox fil = new VBox(10);
        for (MessageDto m : l.messages()) fil.getChildren().add(Composants.bulle(m.contenu(), (m.moi() ? "Vous (médiateur)" : m.auteur()) + " · " + Ui.heure(m.envoyeLe()), m.moi()));
        if (l.messages().isEmpty()) fil.getChildren().add(Composants.texte("Aucun message pour l’instant."));
        VBox droite = Ui.colonne(460, Ui.carte(infos));
        boolean ouvert = l.statut() == StatutLitige.OUVERT || l.statut() == StatutLitige.EN_MEDIATION;
        VBox gauche = Ui.colonne(680, Ui.carte(Composants.titreSection("Échanges"), fil));
        if (ouvert) {
            TextArea texte = Ui.zoneTexte("Message aux deux parties", 3);
            Button envoyer = Composants.bouton("Envoyer", TypeBouton.PRINCIPAL, "send");
            envoyer.setOnAction(e -> { if (!texte.getText().isBlank())
                Ui.agir(envoyer, message, () -> ServiceAdministration.messageLitige(l.id(), texte.getText()), (LitigeDto x) -> g.afficherEcran(ecranLitige(x))); });
            gauche.getChildren().addAll(texte, envoyer);
            TextArea notes = Ui.zoneTexte("Notes de médiation (visibles par l’administration seulement)", 3);
            notes.setText(l.notes() == null ? "" : l.notes());
            ComboBox<StatutLitige> decision = Ui.liste("Décision", List.of(StatutLitige.EN_MEDIATION, StatutLitige.RESOLU_AMIABLE, StatutLitige.CLOS, StatutLitige.SANS_ACCORD),
                    s -> switch (s) { case EN_MEDIATION -> "Prendre en médiation"; case RESOLU_AMIABLE -> "Résolu à l’amiable"; case CLOS -> "Clore";
                        case SANS_ACCORD -> "Clore sans accord"; case OUVERT -> "Ouvert"; });
            Button appliquer = Composants.bouton("Appliquer", TypeBouton.PLEIN, "check");
            appliquer.setOnAction(e -> {
                if (decision.getValue() == null) { Ui.montrer(message, "Choisissez la décision."); return; }
                Ui.agir(appliquer, message, () -> ServiceAdministration.deciderLitige(l.id(), new LitigeDecision(decision.getValue(), notes.getText())),
                        (LitigeDto x) -> g.afficherEcran(ecranLitige(x)));
            });
            droite.getChildren().add(Ui.carte(Composants.titreSection("Décision"), notes, decision, appliquer));
        } else if (l.notes() != null) {
            droite.getChildren().add(Ui.carte(Composants.titreSection("Notes"), Composants.texte(l.notes())));
        }
        return new VBox(20, Ui.retour("Litiges", this::litiges), Composants.titre(l.reference() + " · " + l.motif()), new HBox(28, gauche, droite), message);
    }

    void demandes() {
        charger("Service client", ServiceAdministration::demandes, l -> {
            List<HBox> lignes = l.stream().map(d -> Ui.ligneCliquable("help", d.numero() + " · " + d.sujet(), d.utilisateur() + " · " + Ui.tel(d.telephone())
                    + " · " + Ui.dateHeure(d.creeeLe()), Ui.badge(d.statut()), () -> demande(d.id()))).toList();
            return new VBox(24, Composants.titre("Service client", "Demandes envoyées depuis « Aide et service client »."),
                    lignes.isEmpty() ? Ui.vide("help", "Aucune demande", "Les demandes des utilisateurs apparaîtront ici.") : Ui.liste(lignes));
        });
    }

    void demande(long id) { charger("Demande", () -> ServiceAdministration.demande(id), this::ecranDemande); }

    private Parent ecranDemande(DemandeScDto d) {
        Label message = Ui.ligneErreur();
        VBox fil = new VBox(10);
        for (MessageDto m : d.messages()) fil.getChildren().add(Composants.bulle(m.contenu(), (m.moi() ? "Service client" : m.auteur()) + " · " + Ui.heure(m.envoyeLe()), m.moi()));
        VBox gauche = Ui.colonne(700, Ui.carte(fil));
        HBox actions = Ui.rangee();
        if (d.statut() != StatutDemande.CLOSE) {
            TextArea texte = Ui.zoneTexte("Votre réponse", 3);
            Button envoyer = Composants.bouton("Répondre", TypeBouton.PRINCIPAL, "send");
            envoyer.setOnAction(e -> { if (!texte.getText().isBlank())
                Ui.agir(envoyer, message, () -> ServiceAdministration.repondre(d.id(), texte.getText()), (DemandeScDto x) -> g.afficherEcran(ecranDemande(x))); });
            Button clore = Composants.bouton("Clore la demande", TypeBouton.SECONDAIRE, "check");
            clore.setOnAction(e -> Ui.agir(clore, message, () -> ServiceAdministration.clore(d.id()), (DemandeScDto x) -> g.afficherEcran(ecranDemande(x))));
            gauche.getChildren().add(texte);
            actions.getChildren().addAll(clore, envoyer);
        }
        VBox infos = Composants.lignesInfos(160, new Object[][] {{"Statut", Ui.badge(d.statut())}, {"Utilisateur", d.utilisateur()}, {"Téléphone", Ui.tel(d.telephone())},
                {"Créée le", Ui.dateHeure(d.creeeLe())}, {"Close le", d.closeLe() == null ? "—" : Ui.dateHeure(d.closeLe())}});
        return new VBox(20, Ui.retour("Service client", this::demandes), Composants.titre(d.numero() + " · " + d.sujet()),
                new HBox(28, new VBox(14, gauche, actions, message), Ui.colonne(420, Ui.carte(infos))));
    }

    void securite() {
        charger("Sécurité", ServiceAdministration::securite, s -> {
            Label message = Ui.ligneErreur();
            List<HBox> comptes = s.comptesVerrouilles().stream().map(u -> {
                Button d = Composants.bouton("Déverrouiller", TypeBouton.SECONDAIRE, "lock");
                d.setOnAction(e -> Ui.agir(d, message, () -> ServiceAdministration.deverrouiller(u.id()), x -> securite()));
                return Composants.ligneListe("lock", u.prenom() + " " + u.nom() + " · " + Ui.tel(u.telephone()), u.tentativesEchouees() + " essai(s) échoué(s)"
                        + (u.verrouilleJusquA() == null ? "" : " · verrouillé jusqu’au " + Ui.dateHeure(u.verrouilleJusquA())), d);
            }).toList();
            List<HBox> echecs = s.connexionsEchouees().stream().map(j -> Composants.ligneListe("alert", libelleAction(j.action()),
                    (j.utilisateur() == null ? "Numéro inconnu" : j.utilisateur()) + (j.detail() == null ? "" : " · " + j.detail()), Composants.legende(Ui.dateHeure(j.dateHeure())))).toList();
            List<HBox> admin = s.journalAdministration().stream().map(j -> Composants.ligneListe("shield", libelleActionAdmin(j.action()),
                    (j.utilisateur() == null ? "" : j.utilisateur()) + (j.detail() == null ? "" : " · " + j.detail()), Composants.legende(Ui.dateHeure(j.dateHeure())))).toList();
            return new VBox(24, Composants.titre("Sécurité"), message, new HBox(28,
                    Ui.colonne(600, Composants.titreSection("Comptes à surveiller"), comptes.isEmpty() ? Composants.texte("Aucun compte verrouillé.") : Ui.liste(comptes),
                            Composants.titreSection("Connexions échouées"), echecs.isEmpty() ? Composants.texte("Aucune.") : Ui.liste(echecs)),
                    Ui.colonne(600, Composants.titreSection("Actions des administrateurs"), admin.isEmpty() ? Composants.texte("Aucune.") : Ui.liste(admin))));
        });
    }

    void parametres() { charger("Paramètres", ServiceAdministration::parametres, this::ecranParametres); }

    private Parent ecranParametres(List<ParametreDto> l) {
        Label message = Ui.ligneErreur();
        List<HBox> lignes = l.stream().map(p -> {
            TextField v = Ui.saisie(p.valeur());
            v.setText(p.valeur());
            v.setPrefWidth(180);
            Button ok = Composants.bouton("Enregistrer", TypeBouton.SECONDAIRE);
            ok.setOnAction(e -> Ui.agir(ok, message, () -> ServiceAdministration.modifierParametre(p.cle(), v.getText()), (List<ParametreDto> x) -> g.afficherEcran(ecranParametres(x))));
            return Composants.ligneListe("settings", p.description() == null ? p.cle() : p.description(), p.cle() + " · modifié le " + Ui.date(p.modifieLe()), Ui.rangee(v, ok));
        }).toList();
        return new VBox(24, Composants.titre("Paramètres de la plateforme", "Chaque changement est tracé dans le journal d’administration."), message, Ui.liste(lignes));
    }
}
