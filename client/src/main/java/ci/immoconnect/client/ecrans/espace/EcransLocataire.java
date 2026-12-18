package ci.immoconnect.client.ecrans.espace;

import ci.immoconnect.client.services.*;
import ci.immoconnect.client.ui.*;
import ci.immoconnect.client.ui.Composants.Statut;
import ci.immoconnect.client.ui.Composants.TypeBouton;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

final class EcransLocataire {
    private final Contexte c;

    EcransLocataire(Contexte c) { this.c = c; }

    private record DonneesAccueil(Resume resume, List<LogementLocataireDto> logements, List<EcheanceDto> echeances, List<ContratDto> contrats) { }

    void accueil() {
        c.onglet("Accueil");
        c.charger("Accueil", () -> new DonneesAccueil(ServiceMoi.resume(), ServiceGestion.mesLogements(), ServiceGestion.echeances(null), ServiceGestion.contrats()),
                d -> ecranAccueil(d.resume(), d.logements(), d.echeances(), d.contrats()));
    }

    private Parent ecranAccueil(Resume r, List<LogementLocataireDto> logements, List<EcheanceDto> echeances, List<ContratDto> contrats) {
        c.g.getBarreHaut().setNotificationsNonLues(r.notificationsNonLues() > 0);
        String prenom = Session.profil() == null ? "" : Session.profil().prenom();
        VBox ecran = new VBox(28);
        if (logements.isEmpty()) {
            ecran.getChildren().add(Composants.titre("Bienvenue, " + prenom, "Votre espace est prêt. Rejoignez votre logement pour commencer."));
            Button rejoindre = Composants.bouton("Rejoindre un logement", TypeBouton.PRINCIPAL, "key");
            rejoindre.setOnAction(e -> rejoindre());
            VBox vide = Composants.etatVide("key", "Vous n’avez pas encore de logement",
                    "Demandez le code d’invitation à votre propriétaire, puis saisissez-le ici pour rejoindre votre logement.", rejoindre);
            vide.setPrefWidth(760);
            HBox[] etapes = {Composants.ligneListe("key", "1. Rejoindre votre logement", "Avec le code reçu", Composants.badge("À faire", Statut.INFO)),
                    Composants.ligneListe("filecheck", "2. Accepter votre contrat", "Puis payer la caution", Composants.badge("À faire", Statut.INFO)),
                    Composants.ligneListe("banknote", "3. Payer vos loyers", "Et garder vos reçus", Composants.badge("À faire", Statut.INFO))};
            VBox col = new VBox(12, Composants.titreSection("Vos premières étapes"), Composants.liste(etapes));
            col.setPrefWidth(420);
            ecran.getChildren().add(new HBox(36, vide, col));
            return ecran;
        }
        ecran.getChildren().add(Composants.titre("Bonjour, " + prenom, "Voici l’essentiel de votre location."));
        EcheanceDto prochaine = echeances.stream().filter(e -> e.statut() != StatutEcheance.PAYE).min(Comparator.comparing(EcheanceDto::dateLimite)).orElse(null);
        long retards = echeances.stream().filter(e -> e.statut() == StatutEcheance.EN_RETARD).count();
        ecran.getChildren().add(new HBox(18,
                EcransProprietaire.stat("Prochain loyer", prochaine == null ? "—" : Ui.m(prochaine.montantFcfa()), "banknote", null),
                EcransProprietaire.stat("À payer avant le", prochaine == null ? "—" : Ui.date(prochaine.dateLimite()), "calendar", null),
                EcransProprietaire.stat("Loyers en retard", String.valueOf(retards), "alert", retards > 0 ? "refus" : null)));
        List<HBox> afaire = new ArrayList<>();
        for (LogementLocataireDto l : logements) if (l.codeStatut() == StatutCode.UTILISE)
            afaire.add(Ui.ligneCliquable("clock", "En attente de confirmation", l.bien() + " · " + l.logement() + " · " + l.proprietaire(), Ui.badge(l.codeStatut()),
                    () -> attente(l)));
        for (ContratDto k : contrats) if (k.statut() == StatutContrat.PROPOSE)
            afaire.add(Ui.ligneCliquable("filecheck", "Contrat " + k.numero() + " à accepter", k.bien() + " · " + k.logement(), Ui.badge(k.statut()), () -> c.communs.contrat(k.id())));
        for (ContratDto k : contrats) if (k.statut() == StatutContrat.ACCEPTE && !k.cautionPayee())
            afaire.add(Ui.ligneCliquable("wallet", "Caution à payer : " + Ui.m(k.cautionFcfa()), k.bien() + " · " + k.logement(), Composants.badge("À payer", Statut.ATTENTE),
                    () -> payerCaution(k)));
        if (prochaine != null) afaire.add(Ui.ligneCliquable("banknote", "Payer le loyer de " + Ui.periode(prochaine.periode()), prochaine.logement(),
                Ui.badge(prochaine.statut()), () -> payer(prochaine)));
        VBox gauche = Ui.colonne(700, Composants.titreSection("À faire"), afaire.isEmpty() ? Composants.texte("Rien à faire pour le moment. Tout est à jour.") : Ui.liste(afaire));
        List<HBox> raccourcis = List.of(
                Ui.ligneCliquable("banknote", "Mes loyers", null, null, this::mesLoyers),
                Ui.ligneCliquable("file", "Mes reçus et quittances", null, null, () -> c.communs.recus()),
                Ui.ligneCliquable("alert", "Signaler un problème", null, null, this::nouvelleReclamation),
                Ui.ligneCliquable("message", "Écrire au propriétaire", null, null, () -> c.communs.messagerie(null)),
                Ui.ligneCliquable("key", "Rejoindre un autre logement", null, null, this::rejoindre));
        ecran.getChildren().add(new HBox(28, gauche, Ui.colonne(440, Composants.titreSection("Raccourcis"), Ui.liste(raccourcis))));
        return ecran;
    }

    void rejoindre() {
        c.onglet("Mes logements");
        TextField code = Ui.saisie("ABC-DEF-GHJ");
        code.setStyle("-fx-font-size: 22px;");
        code.textProperty().addListener((o, a, n) -> { if (n != null && !n.equals(n.toUpperCase())) code.setText(n.toUpperCase()); });
        Label erreur = Ui.ligneErreur();
        Button valider = Composants.bouton("Rejoindre le logement", TypeBouton.PRINCIPAL, "key");
        valider.setOnAction(e -> {
            if (code.getText().replaceAll("[^A-Za-z0-9]", "").length() != 9) { Ui.montrer(erreur, "Le code a 9 caractères, par exemple ABC-DEF-GHJ."); return; }
            Ui.agir(valider, erreur, () -> ServiceGestion.rejoindre(code.getText()), (CodeInvitationDto k) -> mesLogements());
        });
        code.setOnAction(e -> valider.fire());
        VBox carte = Ui.carte(Composants.champ("Code d’invitation", code, "key", "Reçu de votre propriétaire (SMS, WhatsApp...)."), erreur, valider,
                Composants.bandeau("Après la saisie, votre propriétaire confirme votre arrivée. Vous recevez alors une notification.", false));
        carte.setMaxWidth(560);
        c.afficher(new VBox(24, Ui.retour("Mes logements", this::mesLogements), Composants.titre("Rejoindre un logement", "Saisissez le code donné par votre propriétaire."), carte));
    }

    private void attente(LogementLocataireDto l) {
        String[][] jalons = {{"Code saisi", null, "fait"}, {"Confirmation du propriétaire", l.proprietaire() + " doit confirmer votre arrivée.", "en-cours"},
                {"Contrat", "Le propriétaire vous l’enverra ensuite.", "a-faire"}};
        Button retour = Composants.bouton("Mes logements", TypeBouton.SECONDAIRE);
        retour.setOnAction(e -> mesLogements());
        c.afficher(new VBox(24, Composants.titre("En attente de confirmation", l.bien() + " · " + l.logement()),
                Ui.carte(Composants.chronologie(jalons)), retour));
    }

    void mesLogements() {
        c.onglet("Mes logements");
        c.charger("Mes logements", ServiceGestion::mesLogements, l -> {
            Button rejoindre = Composants.bouton("Rejoindre un logement", TypeBouton.PRINCIPAL, "key");
            rejoindre.setOnAction(e -> rejoindre());
            if (l.isEmpty()) return new VBox(24, Composants.titre("Mes logements"), Composants.etatVide("key", "Aucun logement",
                    "Demandez le code d’invitation à votre propriétaire, puis saisissez-le pour rejoindre votre logement.", rejoindre));
            List<HBox> lignes = l.stream().map(x -> Ui.ligneCliquable(Ui.icone(x.bienType()), x.bien() + " · " + x.logement(),
                    x.adresse() + " · " + Ui.m(x.loyerFcfa()) + " / mois · " + x.proprietaire(),
                    x.contratStatut() != null ? Ui.badge(x.contratStatut()) : Ui.badge(x.codeStatut()),
                    () -> { if (x.codeStatut() == StatutCode.UTILISE) attente(x); else logement(x); })).toList();
            return new VBox(24, Composants.barreTitre("Mes logements", rejoindre), Ui.liste(lignes));
        });
    }

    private void logement(LogementLocataireDto l) {
        VBox infos = Composants.lignesInfos(200, new Object[][] {
                {"Logement", l.bien() + " · " + l.logement()}, {"Type", Ui.libelle(l.bienType())}, {"Adresse", l.adresse()},
                {"Pièces", l.nombrePieces() == null ? "—" : l.nombrePieces() + (l.meuble() ? " · meublé" : "")},
                {"Loyer", Ui.m(l.loyerFcfa()) + " / mois"}, {"Charges", Ui.m(l.chargesFcfa()) + " / mois"},
                {"Caution", l.cautionMois() == 0 ? "Sans caution" : l.cautionMois() + " mois de loyer"},
                {"Propriétaire", l.proprietaire() + (l.proprietaireTelephone() == null ? "" : " · " + Ui.tel(l.proprietaireTelephone()))},
                {"Arrivée", Ui.badge(l.codeStatut())},
                {"Contrat", l.contratStatut() == null ? Composants.badge("Pas encore reçu", Statut.INFO) : Ui.badge(l.contratStatut())}});
        HBox actions = Ui.rangee();
        if (l.contratId() != null) {
            Button contrat = Composants.bouton(l.contratStatut() == StatutContrat.PROPOSE ? "Voir et accepter le contrat" : "Voir le contrat",
                    l.contratStatut() == StatutContrat.PROPOSE ? TypeBouton.PRINCIPAL : TypeBouton.SECONDAIRE, "filecheck");
            contrat.setOnAction(e -> c.communs.contrat(l.contratId()));
            actions.getChildren().add(contrat);
        }
        if (l.codeStatut() == StatutCode.CONFIRME) {
            Button loyers = Composants.bouton("Mes loyers", TypeBouton.SECONDAIRE, "banknote");
            loyers.setOnAction(e -> mesLoyers());
            Button probleme = Composants.bouton("Signaler un problème", TypeBouton.SECONDAIRE, "alert");
            probleme.setOnAction(e -> nouvelleReclamation());
            Button message = Composants.bouton("Écrire au propriétaire", TypeBouton.SECONDAIRE, "message");
            message.setOnAction(e -> c.communs.messagerie(l.conversationId()));
            actions.getChildren().addAll(loyers, probleme, message);
        }
        if (l.codeStatut() == StatutCode.REFUSE)
            actions.getChildren().add(Composants.bandeau("Le propriétaire n’a pas confirmé votre arrivée. Vérifiez le code avec lui.", true));
        VBox carte = Ui.carte(infos);
        carte.setMaxWidth(820);
        c.afficher(new VBox(24, Ui.retour("Mes logements", this::mesLogements), Composants.titre(l.bien() + " · " + l.logement()), carte, actions));
    }

    private record DonneesLoyers(List<EcheanceDto> echeances, List<PaiementDto> paiements, List<ContratDto> contrats) { }

    void mesLoyers() {
        c.onglet("Mes loyers");
        c.charger("Mes loyers", () -> new DonneesLoyers(ServiceGestion.echeances(null), ServiceGestion.paiements(), ServiceGestion.contrats()),
                d -> ecranLoyers(d.echeances(), d.paiements(), d.contrats()));
    }

    private Parent ecranLoyers(List<EcheanceDto> echeances, List<PaiementDto> paiements, List<ContratDto> contrats) {
        List<EcheanceDto> aPayer = echeances.stream().filter(e -> e.statut() != StatutEcheance.PAYE).toList();
        long du = aPayer.stream().filter(e -> e.statut() != StatutEcheance.A_VENIR).mapToLong(e -> e.montantFcfa().longValue()).sum();
        long paye = paiements.stream().filter(p -> p.statut() == StatutPaiement.VALIDE).mapToLong(p -> p.montantFcfa().longValue()).sum();
        HBox chiffres = new HBox(18, EcransProprietaire.stat("À payer maintenant", Formats.montant(du), "banknote", du > 0 ? "refus" : null),
                EcransProprietaire.stat("Déjà payé", Formats.montant(paye), "check", null),
                EcransProprietaire.stat("Échéances restantes", String.valueOf(aPayer.size()), "calendar", null));
        VBox ecran = new VBox(24, Composants.titre("Mes loyers", "Vos échéances et l’historique de vos paiements."), chiffres);
        for (ContratDto k : contrats) if (k.statut() == StatutContrat.ACCEPTE && !k.cautionPayee()) {
            Button caution = Composants.bouton("Payer la caution (" + Ui.m(k.cautionFcfa()) + ")", TypeBouton.PLEIN, "wallet");
            caution.setOnAction(e -> payerCaution(k));
            ecran.getChildren().add(Ui.rangee(Composants.bandeau("La caution du contrat " + k.numero() + " n’est pas encore payée.", true), caution));
        }
        List<HBox> lignesEch = aPayer.stream().map(e -> Ui.ligneCliquable("calendar", Ui.periode(e.periode()) + " · " + Ui.m(e.montantFcfa()),
                e.logement() + " · avant le " + Ui.date(e.dateLimite()), Ui.badge(e.statut()), () -> payer(e))).toList();
        List<HBox> lignesPay = paiements.stream().map(p -> Ui.ligneCliquable("banknote", (p.type() == TypePaiement.LOYER ? "Loyer " + Ui.periode(p.periode()) : "Caution")
                + " · " + Ui.m(p.montantFcfa()), Ui.dateHeure(p.valideLe() != null ? p.valideLe() : p.initieLe()) + " · " + Ui.libelle(p.operateur()),
                Ui.badge(p.statut()), () -> c.communs.paiement(p.id()))).toList();
        ecran.getChildren().add(new HBox(28,
                Ui.colonne(600, Composants.titreSection("À payer"), lignesEch.isEmpty() ? Composants.texte(echeances.isEmpty()
                        ? "Les échéances apparaissent quand vous acceptez votre contrat." : "Tout est payé. Merci !") : Ui.liste(lignesEch)),
                Ui.colonne(600, Composants.titreSection("Historique"), lignesPay.isEmpty() ? Composants.texte("Aucun paiement pour l’instant.") : Ui.liste(lignesPay))));
        return ecran;
    }

    void payer(EcheanceDto e) {
        c.onglet("Mes loyers");
        formulairePaiement("Payer le loyer de " + Ui.periode(e.periode()), e.logement(), e.montantFcfa(),
                (o, numero, nom) -> new PaiementDemande(e.id(), null, TypePaiement.LOYER, o, numero, nom));
    }

    void payerCaution(ContratDto k) {
        c.onglet("Mes loyers");
        formulairePaiement("Payer la caution", k.bien() + " · " + k.logement() + " · contrat " + k.numero(), k.cautionFcfa(),
                (o, numero, nom) -> new PaiementDemande(null, k.id(), TypePaiement.CAUTION, o, numero, nom));
    }

    private interface Demande { PaiementDemande creer(Operateur o, String numero, String nom); }

    private void formulairePaiement(String titre, String objet, BigDecimal montant, Demande demande) {
        ToggleGroup op = new ToggleGroup();
        HBox operateurs = EcransProprietaire.tuilesOperateurs(op, Operateur.ORANGE_MONEY);
        Profil p = Session.profil();
        TextField numero = Ui.saisie("07 00 00 00 00");
        numero.setText(p == null ? "" : Formats.telephone(p.telephone()));
        TextField nom = Ui.saisie("Nom du payeur");
        nom.setText(p == null ? "" : p.prenom() + " " + p.nom());
        Label erreur = Ui.ligneErreur();
        Button payer = Composants.bouton("Payer " + Ui.m(montant), TypeBouton.PRINCIPAL, "wallet");
        payer.setOnAction(e -> {
            if (op.getSelectedToggle() == null) { Ui.montrer(erreur, "Choisissez l’opérateur."); return; }
            if (!Formats.telephoneValide(numero.getText())) { Ui.montrer(erreur, "Le numéro doit avoir 10 chiffres."); return; }
            Operateur o = (Operateur) op.getSelectedToggle().getUserData();
            String n = numero.getText().replaceAll("\\D", "");
            FenetreConfirmation f = new FenetreConfirmation("Confirmer le paiement ?")
                    .ajouterLigne("Objet", titre.replace("Payer ", "")).ajouterLigne("Logement", objet).ajouterLigne("Montant", Ui.m(montant))
                    .ajouterLigne("Opérateur", Ui.libelle(o)).ajouterLigne("Numéro débité", Formats.telephone(n))
                    .avertissement("Paiement simulé : aucun argent réel n’est débité. Vérifiez quand même le numéro et le montant.")
                    .boutonConfirmer("Payer " + Ui.m(montant), "wallet");
            f.surConfirmer(() -> {
                String libelle = payer.getText();
                payer.setDisable(true);
                payer.setText("Paiement en cours auprès de " + Ui.libelle(o) + "...");
                Ui.cacher(erreur);
                Taches.lancer(() -> ServiceGestion.payer(demande.creer(o, n, nom.getText())),
                        (PaiementDto r) -> c.afficher(c.communs.ecranPaiement(r, true)),
                        (ServiceException ex) -> {
                            payer.setDisable(false);
                            payer.setText(libelle);
                            Ui.montrer(erreur, ex.getMessage());
                        });
            });
            c.confirmer(f);
        });
        VBox montantBloc = new VBox(4, Composants.legende("Montant à payer"), new Label(Ui.m(montant)));
        ((Label) montantBloc.getChildren().get(1)).getStyleClass().add("stat-valeur");
        VBox carte = Ui.carte(Composants.texte(objet), montantBloc, Composants.titreSection("Opérateur Mobile Money"), operateurs,
                Composants.champ("Numéro à débiter", numero, "phone", null), Composants.champ("Nom du payeur", nom, "user", null), erreur, payer);
        carte.setMaxWidth(820);
        c.afficher(new VBox(24, Ui.retour("Mes loyers", this::mesLoyers), Composants.titre(titre), carte));
    }

    void nouvelleReclamation() {
        c.onglet("Profil");
        c.charger("Nouvelle réclamation", ServiceGestion::mesLogements, logements -> {
            List<LogementLocataireDto> l = logements.stream().filter(x -> x.codeStatut() == StatutCode.CONFIRME).toList();
            if (l.isEmpty()) return new VBox(24, Composants.titre("Nouvelle réclamation"),
                    Ui.vide("home", "Aucun logement confirmé", "Vous pourrez faire une réclamation quand le propriétaire aura confirmé votre arrivée."));
            ComboBox<LogementLocataireDto> logement = Ui.liste("Choisir le logement", l, x -> x.bien() + " · " + x.logement());
            logement.setValue(l.get(0));
            ToggleGroup cat = new ToggleGroup();
            FlowPane categories = new FlowPane(12, 12);
            String[] icones = {"settings", "info", "shield", "users", "help"};
            CategorieReclamation[] valeurs = CategorieReclamation.values();
            for (int i = 0; i < valeurs.length; i++) {
                ToggleButton t = Composants.tuile(Ui.libelle(valeurs[i]), null, icones[i], cat);
                t.setUserData(valeurs[i]);
                t.setPrefWidth(210);
                categories.getChildren().add(t);
            }
            TextField objet = Ui.saisie("Ex. : fuite d’eau sous l’évier");
            TextArea description = Ui.zoneTexte("Décrivez le problème : depuis quand, où, ce que vous avez constaté...", 4);
            CheckBox urgente = new CheckBox("C’est urgent (sécurité, plus d’eau ou d’électricité...)");
            List<String> images = new ArrayList<>();
            HBox vignettes = new HBox(10);
            Label erreur = Ui.ligneErreur();
            Button photo = Composants.bouton("Ajouter une photo", TypeBouton.SECONDAIRE, "camera");
            photo.setOnAction(e -> {
                if (images.size() >= 3) { Ui.montrer(erreur, "3 photos au plus."); return; }
                try {
                    String p = Ui.choisirPhoto(c.fenetre());
                    if (p != null) { images.add(p); vignettes.getChildren().add(Ui.vignette(p, 120, 90)); }
                } catch (ServiceException ex) { Ui.montrer(erreur, ex.getMessage()); }
            });
            Button envoyer = Composants.bouton("Envoyer la réclamation", TypeBouton.PRINCIPAL, "send");
            envoyer.setOnAction(e -> {
                if (cat.getSelectedToggle() == null) { Ui.montrer(erreur, "Choisissez la catégorie."); return; }
                if (objet.getText().isBlank() || description.getText().isBlank()) { Ui.montrer(erreur, "Indiquez l’objet et la description."); return; }
                Ui.agir(envoyer, erreur, () -> ServiceGestion.creerReclamation(new ReclamationSaisie(logement.getValue().logementId(),
                        (CategorieReclamation) cat.getSelectedToggle().getUserData(), objet.getText(), description.getText(), urgente.isSelected(), images)),
                        (ReclamationDto r) -> c.communs.reclamation(r.id()));
            });
            VBox carte = Ui.carte(Ui.champ("Logement", logement, null), Composants.titreSection("Catégorie"), categories,
                    Composants.champ("Objet", objet, null, null), Ui.champ("Description", description, null), urgente,
                    Ui.rangee(photo, Composants.legende("3 photos au plus")), vignettes, erreur, envoyer);
            carte.setMaxWidth(900);
            return new VBox(24, Ui.retour("Mes réclamations", () -> c.communs.reclamations()), Composants.titre("Nouvelle réclamation",
                    "Votre propriétaire est prévenu tout de suite."), carte);
        });
    }

    static Node espace() { Region r = new Region(); r.setMinWidth(8); return r; }

    static Pos gauche() { return Pos.CENTER_LEFT; }
}
