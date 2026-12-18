package ci.immoconnect.client.ecrans.espace;

import ci.immoconnect.client.services.*;
import ci.immoconnect.client.ui.*;
import ci.immoconnect.client.ui.Composants.Statut;
import ci.immoconnect.client.ui.Composants.TypeBouton;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;

final class EcransCommuns {
    private final Contexte c;

    EcransCommuns(Contexte c) { this.c = c; }

    void profil() {
        c.onglet("Profil");
        Profil p = Session.profil();
        VBox infos = Composants.lignesInfos(180, new Object[][] {
                {"Nom complet", p.prenom() + " " + p.nom()},
                {"Téléphone", Formats.telephone(p.telephone())},
                {"E-mail", p.email() == null ? "Non renseigné" : p.email()},
                {"Profil", p.role() == Role.LOCATAIRE ? "Locataire" : "Propriétaire"},
                {"Pièce d’identité", p.pieceExaminee() ? Composants.badge("Vérifiée", Statut.PAYE) : Composants.badge("Non vérifiée", Statut.ATTENTE)}});
        Button modifier = Composants.bouton("Modifier mes informations", TypeBouton.SECONDAIRE, "settings");
        modifier.setOnAction(e -> modifierProfil());
        VBox carte = Ui.carte(Composants.titreSection("Mes informations"), infos, modifier);

        List<HBox> menu = new ArrayList<>();
        if (c.estProprietaire()) {
            menu.add(Ui.ligneCliquable("users", "Mes locataires", "Fiches, contrats, messages", null, () -> c.proprietaire.locataires()));
            menu.add(Ui.ligneCliquable("key", "Codes d’invitation", "Qui a reçu quel code", null, () -> c.proprietaire.codes()));
            menu.add(Ui.ligneCliquable("filecheck", "Contrats", "Établis, acceptés, résiliés", null, this::contrats));
            menu.add(Ui.ligneCliquable("file", "Reçus et quittances", "Tous les reçus de vos locataires", null, this::recus));
            menu.add(Ui.ligneCliquable("alert", "Réclamations reçues", "Pannes, eau, sécurité...", null, this::reclamations));
            menu.add(Ui.ligneCliquable("shield", "Litiges", "Médiation IMMOConnect", null, this::litiges));
            menu.add(Ui.ligneCliquable("wallet", "Compte de réception", "Où vous recevez vos loyers", null, () -> c.proprietaire.compteReception()));
            menu.add(Ui.ligneCliquable("star", "Abonnement", "Votre plan et ses limites", null, () -> c.proprietaire.abonnement()));
        } else {
            menu.add(Ui.ligneCliquable("filecheck", "Mes contrats", "Consulter, accepter, télécharger", null, this::contrats));
            menu.add(Ui.ligneCliquable("file", "Mes reçus et quittances", "Télécharger en PDF", null, this::recus));
            menu.add(Ui.ligneCliquable("alert", "Mes réclamations", "Signaler un problème au propriétaire", null, this::reclamations));
            menu.add(Ui.ligneCliquable("shield", "Litiges", "Médiation IMMOConnect", null, this::litiges));
        }
        menu.add(Ui.ligneCliquable("filecheck", "Mes pièces", "Identité et justificatifs", null, this::pieces));
        menu.add(Ui.ligneCliquable("bell", "Notifications", null, null, this::notifications));
        menu.add(Ui.ligneCliquable("settings", "Paramètres", "Alertes, mot de passe", null, this::parametres));
        menu.add(Ui.ligneCliquable("help", "Aide et service client", null, null, this::aide));
        menu.add(Ui.ligneCliquable("trash", "Supprimer mon compte", null, null, this::supprimer));

        Button deconnexion = Composants.bouton("Me déconnecter", TypeBouton.DANGER_CONTOUR, "logout");
        deconnexion.setOnAction(e -> {
            FenetreConfirmation f = new FenetreConfirmation("Se déconnecter ?")
                    .avertissement("Vous devrez saisir à nouveau votre mot de passe pour revenir.")
                    .boutonConfirmer("Me déconnecter", "logout");
            f.surConfirmer(() -> Taches.lancer(ServiceComptes::deconnecter, c.versAccueilApplication, ex -> c.versAccueilApplication.run()));
            c.confirmer(f);
        });
        VBox gauche = Ui.colonne(560, carte, deconnexion);
        VBox droite = Ui.colonne(560, Composants.titreSection("Mon espace"), Ui.liste(menu));
        c.afficher(new VBox(24, Composants.titre("Mon profil", "Vos informations et tout votre compte."), new HBox(28, gauche, droite)));
    }

    private void modifierProfil() {
        Profil p = Session.profil();
        TextField prenom = Ui.saisie("Prénom"); prenom.setText(p.prenom());
        TextField nom = Ui.saisie("Nom"); nom.setText(p.nom());
        TextField email = Ui.saisie("exemple@mail.com"); email.setText(p.email() == null ? "" : p.email());
        Label erreur = Ui.ligneErreur();
        Button enregistrer = Composants.bouton("Enregistrer", TypeBouton.PRINCIPAL, "check");
        enregistrer.setOnAction(e -> Ui.agir(enregistrer, erreur, () -> ServiceMoi.modifier(new ProfilModif(nom.getText(), prenom.getText(), email.getText())),
                (Profil r) -> profil()));
        VBox f = new VBox(16, Composants.champ("Prénom", prenom, "user", null), Composants.champ("Nom", nom, "user", null),
                Composants.champ("E-mail (facultatif)", email, "mail", null), erreur, enregistrer);
        f.setMaxWidth(520);
        c.afficher(new VBox(20, Ui.retour("Mon profil", this::profil), Composants.titre("Modifier mes informations"), Ui.carte(f)));
    }

    void parametres() {
        c.onglet("Profil");
        c.charger("Paramètres", ServiceMoi::preferences, this::ecranParametres);
    }

    private Parent ecranParametres(PreferencesDto p) {
        Interrupteur loyers = new Interrupteur(p.alerteLoyers(), "Alertes de loyers");
        Interrupteur messages = new Interrupteur(p.alerteMessages(), "Alertes de messages");
        Interrupteur rappels = new Interrupteur(p.rappelsEcheance(), "Rappels d’échéance");
        Interrupteur demandes = new Interrupteur(p.alerteDemandes(), "Alertes de demandes");
        Label ok = new Label();
        ok.getStyleClass().add("aide");
        Runnable sauver = () -> Taches.lancer(() -> ServiceMoi.modifierPreferences(new PreferencesDto("fr", loyers.isSelectionne(), messages.isSelectionne(),
                rappels.isSelectionne(), demandes.isSelectionne())), (PreferencesDto r) -> ok.setText("Préférences enregistrées."), ex -> ok.setText(ex.getMessage()));
        for (Interrupteur i : new Interrupteur[] {loyers, messages, rappels, demandes}) i.selectionneProperty().addListener((o, a, n) -> sauver.run());
        VBox alertes = Ui.carte(Composants.titreSection("Alertes"),
                Composants.liste(Composants.ligneListe("banknote", "Loyers", "Paiements reçus ou à faire", loyers),
                        Composants.ligneListe("message", "Messages", "Nouveaux messages", messages),
                        Composants.ligneListe("calendar", "Rappels d’échéance", "Quelques jours avant la date limite", rappels),
                        Composants.ligneListe("bell", "Demandes", "Codes, contrats, réclamations", demandes)), ok,
                Composants.ligneListe("info", "Langue", "Français", null));

        PasswordField ancien = new PasswordField();
        PasswordField nouveau = new PasswordField();
        PasswordField confirmation = new PasswordField();
        Label erreur = Ui.ligneErreur();
        Label reussi = new Label();
        reussi.getStyleClass().add("aide");
        Button changer = Composants.bouton("Changer mon mot de passe", TypeBouton.PRINCIPAL, "lock");
        changer.setOnAction(e -> {
            if (nouveau.getText().length() < 8 || !nouveau.getText().matches(".*[A-Za-z].*") || !nouveau.getText().matches(".*[0-9].*")) {
                Ui.montrer(erreur, "8 caractères au moins, avec une lettre et un chiffre."); return;
            }
            if (!nouveau.getText().equals(confirmation.getText())) { Ui.montrer(erreur, "Les deux mots de passe ne sont pas identiques."); return; }
            Ui.agir(changer, erreur, () -> { ServiceMoi.changerMotDePasse(ancien.getText(), nouveau.getText()); return Boolean.TRUE; }, r -> {
                ancien.clear(); nouveau.clear(); confirmation.clear(); reussi.setText("Mot de passe changé.");
            });
        });
        VBox mdp = Ui.carte(Composants.titreSection("Mot de passe"), Composants.champ("Mot de passe actuel", ancien, "lock", null),
                Composants.champ("Nouveau mot de passe", nouveau, "lock", "8 caractères au moins, avec une lettre et un chiffre."),
                Composants.champ("Confirmer", confirmation, "lock", null), erreur, reussi, changer);
        return new VBox(24, Ui.retour("Mon profil", this::profil), Composants.titre("Paramètres", "Vos alertes et votre mot de passe."),
                new HBox(28, Ui.colonne(560, alertes), Ui.colonne(560, mdp)));
    }

    void pieces() {
        c.onglet("Profil");
        c.charger("Mes pièces", () -> new DonneesPieces(ServiceGestion.pieces(), c.estProprietaire() ? ServiceGestion.biens() : List.of()),
                d -> ecranPieces(d.pieces(), d.biens()));
    }

    private record DonneesPieces(List<PieceDto> pieces, List<BienResume> biens) { }

    private Parent ecranPieces(List<PieceDto> pieces, List<BienResume> biens) {
        List<HBox> lignes = pieces.stream().map(p -> Composants.ligneListe("filecheck", Ui.libelle(p.type()) + (p.numero() == null ? "" : " · " + p.numero()),
                "Déposée le " + Ui.date(p.deposeeLe()) + (p.bien() != null ? " · " + p.bien() : "")
                        + (p.motifRefus() != null ? " · Motif : " + p.motifRefus() : ""), Ui.badge(p.statut()))).toList();
        Node liste = lignes.isEmpty() ? Ui.vide("filecheck", "Aucune pièce déposée",
                "Déposez votre pièce d’identité : l’administration la vérifie et votre profil affiche « Vérifiée ».") : Ui.liste(lignes);

        List<TypePiece> types = c.estProprietaire() ? Arrays.asList(TypePiece.values())
                : List.of(TypePiece.CNI, TypePiece.PASSEPORT, TypePiece.JUSTIFICATIF_DOMICILE, TypePiece.BULLETIN_SALAIRE);
        ComboBox<TypePiece> type = Ui.liste("Choisir le type", types, Ui::libelle);
        TextField numero = Ui.saisie("Numéro de la pièce");
        DatePicker expiration = new DatePicker();
        expiration.setPromptText("jj/mm/aaaa");
        ComboBox<BienResume> bien = Ui.liste("Aucun bien (pièce personnelle)", biens, BienResume::nom);
        Label fichier = Composants.legende("Aucun fichier choisi");
        String[][] choisi = {null};
        Button choisir = Composants.bouton("Choisir le fichier", TypeBouton.SECONDAIRE, "upload");
        Label erreur = Ui.ligneErreur();
        choisir.setOnAction(e -> {
            try {
                String[] f = Ui.choisirPiece(c.fenetre());
                if (f != null) { choisi[0] = f; fichier.setText(f[0]); }
            } catch (ServiceException ex) { Ui.montrer(erreur, ex.getMessage()); }
        });
        Button deposer = Composants.bouton("Déposer la pièce", TypeBouton.PRINCIPAL, "upload");
        deposer.setOnAction(e -> {
            if (type.getValue() == null) { Ui.montrer(erreur, "Choisissez le type de pièce."); return; }
            if (choisi[0] == null) { Ui.montrer(erreur, "Choisissez le fichier (PDF, JPG ou PNG)."); return; }
            Ui.agir(deposer, erreur, () -> ServiceGestion.deposerPiece(new PieceSaisie(type.getValue(), numero.getText(), expiration.getValue(),
                    bien.getValue() == null ? null : bien.getValue().id(), choisi[0][0], choisi[0][1])), (PieceDto p) -> pieces());
        });
        VBox form = Ui.carte(Composants.titreSection("Déposer une pièce"), Ui.champ("Type de pièce", type, null),
                Composants.champ("Numéro (facultatif)", numero, null, null), Ui.champ("Date d’expiration (facultatif)", expiration, null));
        if (c.estProprietaire()) form.getChildren().add(Ui.champ("Bien concerné (titre de propriété)", bien, "Pour une ADU, un ACD ou un titre foncier."));
        form.getChildren().addAll(Ui.rangee(choisir, fichier), erreur, deposer);
        return new VBox(24, Ui.retour("Mon profil", this::profil), Composants.titre("Mes pièces", "Pièces vérifiées par l’administration IMMOConnect."),
                new HBox(28, Ui.colonne(640, liste), Ui.colonne(480, form)));
    }

    void notifications() {
        c.onglet(null);
        c.charger("Notifications", () -> ServiceMoi.notifications(false), this::ecranNotifications);
    }

    private Parent ecranNotifications(List<NotificationDto> l) {
        c.g.getBarreHaut().setNotificationsNonLues(l.stream().anyMatch(n -> !n.lue()));
        Button tout = Composants.bouton("Tout marquer comme lu", TypeBouton.SECONDAIRE, "check");
        tout.setOnAction(e -> Taches.lancer(ServiceGestion::toutMarquerLu, this::notifications, ex -> { }));
        List<HBox> lignes = l.stream().map(n -> Ui.ligneCliquable("bell", n.texte(), Ui.dateHeure(n.creeeLe()), n.lue() ? null : Composants.pointNonLu(),
                () -> { if (!n.lue()) Taches.lancer(() -> ServiceMoi.marquerLue(n.id()), () -> { }, ex -> { }); ouvrirObjet(n); })).toList();
        return new VBox(24, Composants.barreTitre("Notifications", tout),
                lignes.isEmpty() ? Ui.vide("bell", "Aucune notification", "Les paiements, messages, codes et contrats apparaîtront ici.") : Ui.liste(lignes));
    }

    private void ouvrirObjet(NotificationDto n) {
        Long id = n.objetId();
        String t = n.objetType() == null ? "" : n.objetType();
        switch (t) {
            case "CONTRAT" -> { if (id != null) contrat(id); else contrats(); }
            case "PAIEMENT" -> { if (id != null) paiement(id); else recus(); }
            case "RECLAMATION" -> { if (id != null) reclamation(id); else reclamations(); }
            case "LITIGE" -> { if (id != null) litige(id); else litiges(); }
            case "CONVERSATION" -> messagerie(id);
            case "DEMANDE" -> { if (id != null) demande(id); else aide(); }
            case "PIECE" -> pieces();
            case "CODE" -> { if (c.estProprietaire()) c.proprietaire.codes(); }
            case "ABONNEMENT" -> { if (c.estProprietaire()) c.proprietaire.abonnement(); }
            case "LOGEMENT" -> { if (c.estProprietaire()) c.proprietaire.mesBiens(); else c.locataire.mesLogements(); }
            default -> notifications();
        }
    }

    void messagerie(Long ouvrir) {
        c.onglet("Messages");
        c.charger("Messages", ServiceGestion::conversations, l -> ecranMessagerie(l, ouvrir));
    }

    private Parent ecranMessagerie(List<ConversationDto> l, Long ouvrir) {
        if (l.isEmpty()) return new VBox(24, Composants.titre("Messages"), Ui.vide("message", "Aucune conversation",
                c.estProprietaire() ? "Une conversation s’ouvre avec chaque locataire dès que vous le confirmez."
                        : "Une conversation s’ouvre avec votre propriétaire dès qu’il confirme votre arrivée."));
        VBox fil = new VBox(16);
        HBox.setHgrow(fil, Priority.ALWAYS);
        List<HBox> lignes = new ArrayList<>();
        for (ConversationDto conv : l) {
            HBox ligne = Ui.ligneCliquable("user", conv.interlocuteur(), conv.logement() + (conv.dernierMessage() == null ? "" : " · " + abreger(conv.dernierMessage(), 40)),
                    conv.nonLus() > 0 ? Composants.badge(String.valueOf(conv.nonLus()), Statut.ATTENTE) : null, () -> { });
            ligne.setOnMouseClicked(e -> {
                lignes.forEach(x -> x.getStyleClass().remove("selectionnee"));
                ligne.getStyleClass().add("selectionnee");
                ouvrirFil(fil, conv);
            });
            lignes.add(ligne);
        }
        VBox gauche = Ui.colonne(400, Composants.titreSection("Conversations"), Ui.liste(lignes));
        gauche.setMinWidth(380);
        gauche.setMaxWidth(420);
        int index = 0;
        if (ouvrir != null) for (int i = 0; i < l.size(); i++) if (l.get(i).id() == ouvrir) index = i;
        lignes.get(index).getStyleClass().add("selectionnee");
        ouvrirFil(fil, l.get(index));
        return new VBox(24, Composants.titre("Messages", "Échangez avec " + (c.estProprietaire() ? "vos locataires." : "votre propriétaire.")), new HBox(24, gauche, fil));
    }

    private void ouvrirFil(VBox fil, ConversationDto conv) {
        fil.getChildren().setAll(Composants.titreSection(conv.interlocuteur() + " · " + conv.logement()), Ui.attente("Chargement des messages..."));
        Taches.lancer(() -> ServiceGestion.messages(conv.id()), (List<MessageDto> m) -> afficherFil(fil, conv, m),
                ex -> fil.getChildren().setAll(Composants.bandeau(ex.getMessage(), true)));
    }

    private void afficherFil(VBox fil, ConversationDto conv, List<MessageDto> messages) {
        VBox bulles = new VBox(10);
        for (MessageDto m : messages) bulles.getChildren().add(Composants.bulle(m.contenu(), Ui.heure(m.envoyeLe()), m.moi()));
        if (messages.isEmpty()) bulles.getChildren().add(Composants.texte("Aucun message pour l’instant. Écrivez le premier."));
        ScrollPane defil = new ScrollPane(bulles);
        defil.setFitToWidth(true);
        defil.setPrefHeight(380);
        defil.getStyleClass().add("defilement");
        Platform.runLater(() -> defil.setVvalue(1));
        TextField saisie = Ui.saisie("Écrire un message...");
        HBox.setHgrow(saisie, Priority.ALWAYS);
        Button envoyer = Composants.bouton("Envoyer", TypeBouton.PRINCIPAL, "send");
        Label erreur = Ui.ligneErreur();
        Runnable action = () -> {
            if (saisie.getText().isBlank()) return;
            Ui.agir(envoyer, erreur, () -> ServiceGestion.envoyer(conv.id(), saisie.getText()), (List<MessageDto> m) -> afficherFil(fil, conv, m));
        };
        envoyer.setOnAction(e -> action.run());
        saisie.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ENTER) action.run(); });
        VBox carte = Ui.carte(defil, Ui.rangee(saisie, envoyer), erreur);
        fil.getChildren().setAll(Composants.titreSection(conv.interlocuteur() + " · " + conv.logement()), carte);
        Platform.runLater(saisie::requestFocus);
    }

    static String abreger(String s, int n) { return s == null ? "" : (s.length() > n ? s.substring(0, n) + "…" : s); }

    void aide() {
        c.onglet(null);
        c.charger("Aide et service client", ServiceGestion::demandes, this::ecranAide);
    }

    private Parent ecranAide(List<DemandeScDto> demandes) {
        String[][] faq = c.estProprietaire() ? new String[][] {
                {"Comment publier un bien ?", "Mes biens › Publier un bien : 7 étapes (type, description, logements, adresse, photos, conditions, récapitulatif)."},
                {"Comment inviter un locataire ?", "Ouvrez le bien, choisissez un logement libre et créez un code. Donnez ce code au locataire : il le saisit dans son espace."},
                {"Quand suis-je payé ?", "Dès que le locataire paie, le paiement apparaît dans Loyers avec sa quittance. Le paiement est simulé dans cette version."},
                {"Combien de biens puis-je publier ?", "Selon votre abonnement : Gratuit (1 bien), Standard (5 biens), Pro (sans limite)."}}
                : new String[][] {
                {"Comment rejoindre mon logement ?", "Demandez le code d’invitation à votre propriétaire puis saisissez-le dans Mes logements › Rejoindre."},
                {"Comment payer mon loyer ?", "Mes loyers › Payer : choisissez l’opérateur Mobile Money, vérifiez le numéro et le montant, puis confirmez."},
                {"Où trouver mes quittances ?", "Profil › Mes reçus et quittances : chaque reçu se télécharge en PDF."},
                {"Un problème dans le logement ?", "Profil › Mes réclamations › Nouvelle réclamation. Si rien ne bouge, ouvrez un litige : un médiateur intervient."}};
        VBox questions = new VBox(10);
        for (String[] q : faq) {
            TitledPane t = new TitledPane(q[0], Composants.texte(q[1]));
            t.setExpanded(false);
            questions.getChildren().add(t);
        }
        List<HBox> lignes = demandes.stream().map(d -> Ui.ligneCliquable("help", d.numero() + " · " + d.sujet(), "Créée le " + Ui.date(d.creeeLe()),
                Ui.badge(d.statut()), () -> demande(d.id()))).toList();
        TextField sujet = Ui.saisie("Ex. : je n’arrive pas à payer");
        TextArea message = Ui.zoneTexte("Expliquez votre demande", 4);
        Label erreur = Ui.ligneErreur();
        Button envoyer = Composants.bouton("Envoyer au service client", TypeBouton.PRINCIPAL, "send");
        envoyer.setOnAction(e -> {
            if (sujet.getText().isBlank() || message.getText().isBlank()) { Ui.montrer(erreur, "Indiquez le sujet et le message."); return; }
            Ui.agir(envoyer, erreur, () -> ServiceGestion.creerDemande(sujet.getText(), message.getText()), (DemandeScDto d) -> demande(d.id()));
        });
        VBox nouvelle = Ui.carte(Composants.titreSection("Contacter le service client"), Composants.champ("Sujet", sujet, null, null),
                Ui.champ("Message", message, null), erreur, envoyer);
        VBox gauche = Ui.colonne(560, Composants.titreSection("Questions fréquentes"), questions);
        VBox droite = Ui.colonne(560, nouvelle, Composants.titreSection("Mes demandes"),
                lignes.isEmpty() ? Composants.texte("Aucune demande pour l’instant.") : Ui.liste(lignes));
        return new VBox(24, Composants.titre("Aide et service client", "Les réponses aux questions fréquentes, et une équipe pour le reste."), new HBox(28, gauche, droite));
    }

    void demande(long id) {
        c.onglet(null);
        c.charger("Service client", () -> ServiceGestion.demande(id), this::ecranDemande);
    }

    private Parent ecranDemande(DemandeScDto d) {
        VBox fil = filMessages(d.messages());
        VBox bas = new VBox(10);
        if (d.statut() != StatutDemande.CLOSE) {
            bas = zoneReponse("Répondre au service client", texte -> ServiceGestion.messageDemande(d.id(), texte), r -> ecranDemandeAffiche((DemandeScDto) r));
        } else {
            bas.getChildren().add(Composants.bandeau("Cette demande est close. Créez une nouvelle demande si besoin.", false));
        }
        return new VBox(20, Ui.retour("Aide et service client", this::aide),
                Composants.barreTitre(d.numero() + " · " + d.sujet(), null), Ui.rangee(Ui.badge(d.statut()), Composants.legende("Créée le " + Ui.dateHeure(d.creeeLe()))),
                Ui.carte(fil), bas);
    }

    private void ecranDemandeAffiche(DemandeScDto d) { c.afficher(ecranDemande(d)); }

    static VBox filMessages(List<MessageDto> messages) {
        VBox v = new VBox(10);
        for (MessageDto m : messages) {
            HBox b = Composants.bulle(m.contenu(), (m.moi() ? "" : m.auteur() + " · ") + Ui.heure(m.envoyeLe()), m.moi());
            v.getChildren().add(b);
        }
        if (messages.isEmpty()) v.getChildren().add(Composants.texte("Aucun message pour l’instant."));
        return v;
    }

    static VBox zoneReponse(String invite, Function<String, Object> envoi, Consumer<Object> apres) {
        TextArea t = Ui.zoneTexte(invite, 3);
        Label erreur = Ui.ligneErreur();
        Button b = Composants.bouton("Envoyer", TypeBouton.PRINCIPAL, "send");
        b.setOnAction(e -> {
            if (t.getText().isBlank()) return;
            Ui.agir(b, erreur, () -> envoi.apply(t.getText()), apres);
        });
        HBox.setHgrow(t, Priority.ALWAYS);
        HBox ligne = new HBox(12, t, b);
        ligne.setAlignment(Pos.BOTTOM_LEFT);
        return new VBox(8, ligne, erreur);
    }

    void supprimer() {
        c.onglet("Profil");
        PasswordField mdp = new PasswordField();
        Label erreur = Ui.ligneErreur();
        Button supprimer = Composants.bouton("Supprimer définitivement mon compte", TypeBouton.DANGER, "trash");
        supprimer.setOnAction(e -> {
            if (mdp.getText().isEmpty()) { Ui.montrer(erreur, "Saisissez votre mot de passe."); return; }
            FenetreConfirmation f = new FenetreConfirmation("Supprimer votre compte ?")
                    .avertissement("Cette action est définitive. Vous ne pourrez plus vous connecter avec ce numéro.")
                    .boutonConfirmer("Supprimer", "trash");
            f.surConfirmer(() -> Ui.agir(supprimer, erreur, () -> { ServiceGestion.supprimerCompte(mdp.getText()); return Boolean.TRUE; },
                    r -> { Session.fermer(); c.versAccueilApplication.run(); }));
            c.confirmer(f);
        });
        VBox carte = Ui.carte(Composants.bandeau("Impossible tant qu’un contrat est proposé ou en cours. Résiliez-le ou terminez-le d’abord. "
                        + "Vos reçus et l’historique restent conservés pour les autres parties.", true),
                Composants.champ("Mot de passe", mdp, "lock", "Pour confirmer que c’est bien vous."), erreur, supprimer);
        carte.setMaxWidth(640);
        c.afficher(new VBox(24, Ui.retour("Mon profil", this::profil), Composants.titre("Supprimer mon compte"), carte));
    }

    void contrats() {
        c.onglet("Profil");
        c.charger(c.estProprietaire() ? "Contrats" : "Mes contrats", ServiceGestion::contrats, l -> {
            List<HBox> lignes = l.stream().map(k -> Ui.ligneCliquable("filecheck", k.numero() + " · " + k.bien() + " · " + k.logement(),
                    (c.estProprietaire() ? k.locataire() : k.proprietaire()) + " · " + Ui.m(k.loyerFcfa()) + " / mois · début " + Ui.date(k.debut()),
                    Ui.badge(k.statut()), () -> contrat(k.id()))).toList();
            return new VBox(24, Ui.retour("Mon profil", this::profil), Composants.titre(c.estProprietaire() ? "Contrats" : "Mes contrats"),
                    lignes.isEmpty() ? Ui.vide("filecheck", "Aucun contrat", c.estProprietaire()
                            ? "Confirmez un locataire, puis établissez son contrat depuis sa fiche." : "Votre propriétaire vous enverra le contrat ici.") : Ui.liste(lignes));
        });
    }

    void contrat(long id) {
        c.charger("Contrat", () -> new DonneesContrat(ServiceGestion.contrat(id), ServiceGestion.echeances(id)), d -> ecranContrat(d.contrat(), d.echeances()));
    }

    private record DonneesContrat(ContratDto contrat, List<EcheanceDto> echeances) { }

    private Parent ecranContrat(ContratDto k, List<EcheanceDto> echeances) {
        Label message = Ui.ligneErreur();
        VBox infos = Composants.lignesInfos(220, new Object[][] {
                {"Statut", Ui.badge(k.statut())},
                {"Bien et logement", k.bien() + " · " + k.logement()},
                {"Adresse", k.adresse()},
                {"Propriétaire", k.proprietaire() + " · " + Ui.tel(k.proprietaireTelephone())},
                {"Locataire", k.locataire() + " · " + Ui.tel(k.locataireTelephone())},
                {"Début", Ui.date(k.debut())},
                {"Durée", k.dureeMois() + " mois"},
                {"Loyer", Ui.m(k.loyerFcfa()) + " par mois"},
                {"Charges", Ui.m(k.chargesFcfa()) + " par mois"},
                {"Échéance", "le " + k.jourEcheance() + " de chaque mois"},
                {"Caution", Ui.m(k.cautionFcfa()) + (k.statut() == StatutContrat.ACCEPTE ? (k.cautionPayee() ? " · payée" : " · à payer") : "")}});
        HBox actions = Ui.rangee(Ui.boutonPdf("Télécharger le contrat (PDF)", () -> ServiceGestion.contratPdf(k.id()), message));
        if (!c.estProprietaire() && k.statut() == StatutContrat.PROPOSE) {
            Button accepter = Composants.bouton("Accepter le contrat", TypeBouton.PRINCIPAL, "check");
            accepter.setOnAction(e -> {
                FenetreConfirmation f = new FenetreConfirmation("Accepter ce contrat ?")
                        .ajouterLigne("Logement", k.bien() + " · " + k.logement())
                        .ajouterLigne("Loyer et charges", Ui.m(k.loyerFcfa().add(k.chargesFcfa())) + " par mois")
                        .ajouterLigne("Début et durée", Ui.date(k.debut()) + " · " + k.dureeMois() + " mois")
                        .ajouterLigne("Caution", Ui.m(k.cautionFcfa()))
                        .avertissement("En acceptant, les échéances de loyer sont créées et vous vous engagez à payer aux dates prévues.")
                        .boutonConfirmer("J’accepte le contrat", "check");
                f.surConfirmer(() -> Ui.agir(accepter, message, () -> ServiceGestion.accepterContrat(k.id()), (ContratDto r) -> contrat(r.id())));
                c.confirmer(f);
            });
            Button refuser = Composants.bouton("Refuser", TypeBouton.DANGER_CONTOUR);
            refuser.setOnAction(e -> {
                FenetreConfirmation f = new FenetreConfirmation("Refuser ce contrat ?").avertissement("Le propriétaire sera prévenu.").boutonConfirmer("Refuser", null);
                f.surConfirmer(() -> Ui.agir(refuser, message, () -> ServiceGestion.refuserContrat(k.id()), (ContratDto r) -> contrat(r.id())));
                c.confirmer(f);
            });
            actions.getChildren().addAll(refuser, accepter);
        }
        if (!c.estProprietaire() && k.statut() == StatutContrat.ACCEPTE && !k.cautionPayee()) {
            Button caution = Composants.bouton("Payer la caution", TypeBouton.PRINCIPAL, "wallet");
            caution.setOnAction(e -> c.locataire.payerCaution(k));
            actions.getChildren().add(caution);
        }
        if (c.estProprietaire() && (k.statut() == StatutContrat.ACCEPTE || k.statut() == StatutContrat.PROPOSE)) {
            Button resilier = Composants.bouton("Résilier le contrat", TypeBouton.DANGER_CONTOUR);
            resilier.setOnAction(e -> {
                FenetreConfirmation f = new FenetreConfirmation("Résilier le contrat " + k.numero() + " ?")
                        .avertissement("Le locataire sera prévenu et le logement redeviendra libre.").boutonConfirmer("Résilier", null);
                f.surConfirmer(() -> Ui.agir(resilier, message, () -> ServiceGestion.resilierContrat(k.id()), (ContratDto r) -> contrat(r.id())));
                c.confirmer(f);
            });
            actions.getChildren().add(resilier);
        }
        List<HBox> lignes = echeances.stream().map(e -> {
            Node droite = Ui.rangee(Composants.legende(Ui.m(e.montantFcfa())), Ui.badge(e.statut()));
            if (!c.estProprietaire() && e.statut() != StatutEcheance.PAYE && k.statut() == StatutContrat.ACCEPTE)
                return Ui.ligneCliquable("calendar", Ui.periode(e.periode()), "Avant le " + Ui.date(e.dateLimite()), droite, () -> c.locataire.payer(e));
            if (e.paiementId() != null) return Ui.ligneCliquable("calendar", Ui.periode(e.periode()), "Avant le " + Ui.date(e.dateLimite()), droite, () -> paiement(e.paiementId()));
            return Composants.ligneListe("calendar", Ui.periode(e.periode()), "Avant le " + Ui.date(e.dateLimite()), droite);
        }).toList();
        VBox droite = Ui.colonne(520, Composants.titreSection("Échéances"), lignes.isEmpty()
                ? Composants.texte("Les échéances sont créées quand le locataire accepte le contrat.") : Ui.liste(lignes));
        return new VBox(20, Ui.retour(c.estProprietaire() ? "Contrats" : "Mes contrats", this::contrats),
                Composants.titre("Contrat " + k.numero(), k.bien() + " · " + k.logement()),
                new HBox(28, Ui.colonne(640, Ui.carte(infos), actions, message), droite));
    }

    void paiement(long id) { c.charger("Paiement", () -> ServiceGestion.paiement(id), p -> ecranPaiement(p, false)); }

    Parent ecranPaiement(PaiementDto p, boolean vientDEtrePaye) {
        Label message = Ui.ligneErreur();
        VBox infos = Composants.lignesInfos(220, new Object[][] {
                {"Statut", Ui.badge(p.statut())},
                {"Montant", Ui.m(p.montantFcfa())},
                {"Objet", p.type() == TypePaiement.LOYER ? "Loyer de " + Ui.periode(p.periode()) : "Caution"},
                {"Logement", p.logement()},
                {"Locataire", p.locataire()},
                {"Propriétaire", p.proprietaire()},
                {"Moyen", Ui.libelle(p.operateur()) + " · " + Ui.tel(p.numeroPayeur())},
                {"Payé par", p.nomPayeur()},
                {"Référence", p.reference() + (p.referenceOperateur() == null ? "" : " · " + p.referenceOperateur())},
                {"Date", Ui.dateHeure(p.valideLe() != null ? p.valideLe() : p.initieLe())},
                {"Reçu", p.recuNumero() == null ? "—" : p.recuNumero()}});
        VBox ecran = new VBox(20);
        if (vientDEtrePaye) {
            ecran.getChildren().add(Composants.etatVide("check", "Paiement validé", "Merci ! Le propriétaire est prévenu et votre reçu est prêt.", null));
        } else {
            ecran.getChildren().add(Ui.retour(c.estProprietaire() ? "Loyers" : "Mes loyers", () -> { if (c.estProprietaire()) c.proprietaire.loyers(); else c.locataire.mesLoyers(); }));
            ecran.getChildren().add(Composants.titre("Paiement " + p.reference()));
        }
        HBox actions = Ui.rangee();
        if (p.recuId() != null) actions.getChildren().add(Ui.boutonPdf("Télécharger le reçu (PDF)", () -> ServiceGestion.recuPdf(p.recuId()), message));
        if (vientDEtrePaye) {
            Button fini = Composants.bouton("Retour à mes loyers", TypeBouton.PRINCIPAL);
            fini.setOnAction(e -> c.locataire.mesLoyers());
            actions.getChildren().add(fini);
        }
        Composants.Statut s = Statut.INFO;
        ecran.getChildren().addAll(Ui.carte(infos), Composants.bandeau("Paiement simulé : aucun argent réel n’a été débité.", false), actions, message);
        ((VBox) ecran).setMaxWidth(760);
        return ecran;
    }

    void recus() {
        c.onglet("Profil");
        c.charger(c.estProprietaire() ? "Reçus et quittances" : "Mes reçus et quittances", ServiceGestion::recus, l -> {
            Label message = Ui.ligneErreur();
            List<HBox> lignes = l.stream().map(r -> Composants.ligneListe("file",
                    (r.type() == TypeRecu.QUITTANCE_LOYER ? "Quittance " + Ui.periode(r.periode()) : "Reçu de caution") + " · " + Ui.m(r.montantFcfa()),
                    r.numero() + " · " + r.logement() + (c.estProprietaire() ? " · " + r.locataire() : "") + " · " + Ui.date(r.genereLe()),
                    Ui.boutonPdf("PDF", () -> ServiceGestion.recuPdf(r.id()), message))).toList();
            return new VBox(24, Ui.retour("Mon profil", this::profil), Composants.titre(c.estProprietaire() ? "Reçus et quittances" : "Mes reçus et quittances",
                    "Chaque paiement validé donne un reçu téléchargeable en PDF."), message,
                    lignes.isEmpty() ? Ui.vide("file", "Aucun reçu", "Les reçus apparaissent après chaque paiement de loyer ou de caution.") : Ui.liste(lignes));
        });
    }

    void reclamations() {
        c.onglet("Profil");
        c.charger(c.estProprietaire() ? "Réclamations reçues" : "Mes réclamations", ServiceGestion::reclamations, l -> {
            Button nouvelle = null;
            if (!c.estProprietaire()) {
                nouvelle = Composants.bouton("Nouvelle réclamation", TypeBouton.PRINCIPAL, "plus");
                nouvelle.setOnAction(e -> c.locataire.nouvelleReclamation());
            }
            List<HBox> lignes = l.stream().map(r -> Ui.ligneCliquable(r.urgente() ? "alert" : "help", r.objet(),
                    Ui.libelle(r.categorie()) + " · " + r.logement() + (c.estProprietaire() ? " · " + r.auteur() : "") + " · " + Ui.date(r.creeeLe()),
                    Ui.badge(r.statut()), () -> reclamation(r.id()))).toList();
            return new VBox(24, Ui.retour("Mon profil", this::profil), Composants.barreTitre(c.estProprietaire() ? "Réclamations reçues" : "Mes réclamations", nouvelle),
                    lignes.isEmpty() ? Ui.vide("help", "Aucune réclamation", c.estProprietaire() ? "Les réclamations de vos locataires apparaîtront ici."
                            : "Un problème dans votre logement ? Signalez-le à votre propriétaire.") : Ui.liste(lignes));
        });
    }

    void reclamation(long id) { c.charger("Réclamation", () -> ServiceGestion.reclamation(id), this::ecranReclamation); }

    private Parent ecranReclamation(ReclamationDto r) {
        Label message = Ui.ligneErreur();
        VBox infos = Composants.lignesInfos(200, new Object[][] {
                {"Statut", Ui.badge(r.statut())},
                {"Catégorie", Ui.libelle(r.categorie()) + (r.urgente() ? " · urgente" : "")},
                {"Logement", r.logement()},
                {"Locataire", r.auteur()},
                {"Propriétaire", r.proprietaire()},
                {"Envoyée le", Ui.dateHeure(r.creeeLe())},
                {"Mise à jour", Ui.dateHeure(r.miseAJourLe())}});
        Label description = new Label(r.description());
        description.setWrapText(true);
        HBox images = new HBox(12);
        for (PhotoDto p : r.images()) images.getChildren().add(Ui.vignette(p.donnees(), 200, 150));
        StatutReclamation s = r.statut();
        String[][] jalons = {
                {"Envoyée", Ui.date(r.creeeLe()), "fait"},
                {"Vue par le propriétaire", null, s == StatutReclamation.ENVOYEE ? "en-cours" : "fait"},
                {"En cours de traitement", null, s == StatutReclamation.ENVOYEE || s == StatutReclamation.VUE ? "a-faire" : (s == StatutReclamation.EN_COURS ? "en-cours" : "fait")},
                {"Résolue", null, s == StatutReclamation.RESOLUE || s == StatutReclamation.CLOTUREE ? "fait" : "a-faire"}};
        HBox actions = Ui.rangee();
        boolean active = s != StatutReclamation.CLOTUREE && s != StatutReclamation.EN_LITIGE;
        if (active) {
            if (c.estProprietaire()) {
                if (s == StatutReclamation.ENVOYEE || s == StatutReclamation.ROUVERTE) actions.getChildren().add(boutonStatut(r, "VUE", "Marquer comme vue", TypeBouton.SECONDAIRE, message));
                if (s != StatutReclamation.EN_COURS && s != StatutReclamation.RESOLUE) actions.getChildren().add(boutonStatut(r, "EN_COURS", "Je m’en occupe", TypeBouton.SECONDAIRE, message));
                if (s != StatutReclamation.RESOLUE) actions.getChildren().add(boutonStatut(r, "RESOLUE", "Marquer comme résolue", TypeBouton.PRINCIPAL, message));
            } else {
                if (s == StatutReclamation.RESOLUE) {
                    actions.getChildren().add(boutonStatut(r, "ROUVERTE", "Le problème persiste", TypeBouton.SECONDAIRE, message));
                    actions.getChildren().add(boutonStatut(r, "CLOTUREE", "Clôturer : c’est réglé", TypeBouton.PRINCIPAL, message));
                }
            }
            Button litige = Composants.bouton("Ouvrir un litige", TypeBouton.DANGER_CONTOUR, "shield");
            litige.setOnAction(e -> ouvrirLitige(r.logementId(), r.id(), "Réclamation non résolue : " + r.objet()));
            actions.getChildren().add(litige);
        }
        if (r.litigeId() != null) {
            Button voir = Composants.bouton("Voir le litige", TypeBouton.SECONDAIRE, "shield");
            voir.setOnAction(e -> litige(r.litigeId()));
            actions.getChildren().add(voir);
        }
        VBox gauche = Ui.colonne(640, Ui.carte(Composants.titreSection(r.objet()), description, images), actions, message);
        VBox droite = Ui.colonne(480, Ui.carte(infos), Composants.titreSection("Avancement"), Composants.chronologie(jalons));
        return new VBox(20, Ui.retour(c.estProprietaire() ? "Réclamations reçues" : "Mes réclamations", this::reclamations),
                Composants.titre("Réclamation", r.logement()), new HBox(28, gauche, droite));
    }

    private Button boutonStatut(ReclamationDto r, String statut, String texte, TypeBouton type, Label message) {
        Button b = Composants.bouton(texte, type);
        b.setOnAction(e -> Ui.agir(b, message, () -> ServiceGestion.statutReclamation(r.id(), statut, null), (ReclamationDto x) -> c.afficher(ecranReclamation(x))));
        return b;
    }

    void litiges() {
        c.onglet("Profil");
        c.charger("Litiges", ServiceGestion::litiges, l -> {
            Button ouvrir = Composants.bouton("Ouvrir un litige", TypeBouton.SECONDAIRE, "plus");
            ouvrir.setOnAction(e -> ouvrirLitige(null, null, ""));
            List<HBox> lignes = l.stream().map(x -> Ui.ligneCliquable("shield", x.reference() + " · " + x.motif(), x.logement() + " · ouvert le " + Ui.date(x.ouvertLe())
                    + " par " + x.ouvertPar(), Ui.badge(x.statut()), () -> litige(x.id()))).toList();
            return new VBox(24, Ui.retour("Mon profil", this::profil), Composants.barreTitre("Litiges", ouvrir),
                    Composants.bandeau("Un litige est suivi par un médiateur IMMOConnect. Chacun peut y écrire ; le médiateur propose une solution.", false),
                    lignes.isEmpty() ? Ui.vide("shield", "Aucun litige", "Tant mieux ! Essayez d’abord la messagerie ou une réclamation.") : Ui.liste(lignes));
        });
    }

    void litige(long id) { c.charger("Litige", () -> ServiceGestion.litige(id), this::ecranLitige); }

    private Parent ecranLitige(LitigeDto l) {
        VBox infos = Composants.lignesInfos(200, new Object[][] {
                {"Statut", Ui.badge(l.statut())},
                {"Logement", l.logement()},
                {"Propriétaire", l.proprietaire()},
                {"Locataire", l.locataire() == null ? "—" : l.locataire()},
                {"Ouvert par", l.ouvertPar() + " · " + Ui.date(l.ouvertLe())},
                {"Clos le", l.closLe() == null ? "—" : Ui.date(l.closLe())}});
        VBox bas = l.statut() == StatutLitige.OUVERT || l.statut() == StatutLitige.EN_MEDIATION
                ? zoneReponse("Écrire au médiateur et à l’autre partie", t -> ServiceGestion.messageLitige(l.id(), t), r -> c.afficher(ecranLitige((LitigeDto) r)))
                : new VBox(Composants.bandeau("Ce litige est terminé.", false));
        return new VBox(20, Ui.retour("Litiges", this::litiges), Composants.titre(l.reference() + " · " + l.motif()),
                new HBox(28, Ui.colonne(640, Ui.carte(Composants.titreSection("Échanges"), filMessages(l.messages())), bas), Ui.colonne(480, Ui.carte(infos))));
    }

    private record LogementAChoisir(long id, String nom) { }

    void ouvrirLitige(Long logementId, Long reclamationId, String motifPropose) {
        c.charger("Ouvrir un litige", () -> c.estProprietaire() ? ServiceGestion.logements().stream().filter(x -> x.statut() == StatutLogement.OCCUPE)
                        .map(x -> new LogementAChoisir(x.id(), x.bienNom() + " · " + x.nom())).toList()
                        : ServiceGestion.mesLogements().stream().filter(x -> x.codeStatut() == StatutCode.CONFIRME)
                        .map(x -> new LogementAChoisir(x.logementId(), x.bien() + " · " + x.logement())).toList(),
                logements -> {
                    ComboBox<LogementAChoisir> choix = Ui.liste("Choisir le logement", logements, LogementAChoisir::nom);
                    if (logementId != null) logements.stream().filter(o -> o.id() == logementId).findFirst().ifPresent(choix::setValue);
                    choix.setDisable(reclamationId != null);
                    TextField motif = Ui.saisie("Ex. : réparation non faite depuis 3 semaines");
                    motif.setText(motifPropose == null ? "" : motifPropose.length() > 160 ? motifPropose.substring(0, 160) : motifPropose);
                    Label erreur = Ui.ligneErreur();
                    Button ouvrir = Composants.bouton("Ouvrir le litige", TypeBouton.PRINCIPAL, "shield");
                    ouvrir.setOnAction(e -> {
                        if (choix.getValue() == null) { Ui.montrer(erreur, "Choisissez le logement."); return; }
                        if (motif.getText().isBlank()) { Ui.montrer(erreur, "Indiquez le motif."); return; }
                        Ui.agir(ouvrir, erreur, () -> ServiceGestion.ouvrirLitige(new LitigeSaisie(reclamationId, choix.getValue().id(), motif.getText())),
                                (LitigeDto x) -> litige(x.id()));
                    });
                    VBox carte = Ui.carte(Ui.champ("Logement", choix, null), Composants.champ("Motif", motif, null, "160 caractères au plus."), erreur, ouvrir);
                    carte.setMaxWidth(640);
                    return new VBox(24, Ui.retour("Litiges", this::litiges), Composants.titre("Ouvrir un litige",
                            "Un médiateur IMMOConnect suivra l’échange entre le propriétaire et le locataire."), carte);
                });
    }
}
