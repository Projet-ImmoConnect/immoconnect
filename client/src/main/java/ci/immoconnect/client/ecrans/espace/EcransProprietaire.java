package ci.immoconnect.client.ecrans.espace;

import ci.immoconnect.client.services.*;
import ci.immoconnect.client.ui.*;
import ci.immoconnect.client.ui.Composants.Statut;
import ci.immoconnect.client.ui.Composants.TypeBouton;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;

final class EcransProprietaire {
    static final List<String> COMMUNES = List.of("Abobo", "Adjamé", "Anyama", "Attécoubé", "Bingerville", "Cocody", "Koumassi", "Marcory",
            "Plateau", "Port-Bouët", "Songon", "Treichville", "Yopougon", "Bouaké", "Yamoussoukro", "San-Pédro", "Daloa", "Korhogo", "Grand-Bassam");
    private final Contexte c;

    EcransProprietaire(Contexte c) { this.c = c; }

    private record DonneesAccueil(Resume resume, List<CodeInvitationDto> codes, List<ReclamationDto> reclamations, List<ContratDto> contrats) { }

    void accueil() {
        c.onglet("Accueil");
        c.charger("Accueil", () -> new DonneesAccueil(ServiceMoi.resume(), ServiceGestion.codes(), ServiceGestion.reclamations(), ServiceGestion.contrats()),
                d -> ecranAccueil(d.resume(), d.codes(), d.reclamations(), d.contrats()));
    }

    private Parent ecranAccueil(Resume r, List<CodeInvitationDto> codes, List<ReclamationDto> reclamations, List<ContratDto> contrats) {
        c.g.getBarreHaut().setNotificationsNonLues(r.notificationsNonLues() > 0);
        String prenom = Session.profil() == null ? "" : Session.profil().prenom();
        VBox ecran = new VBox(28);
        ecran.getChildren().add(r.biens() == 0 ? Composants.titre("Bienvenue, " + prenom, "Votre espace est prêt. Commencez par publier votre premier bien.")
                : Composants.titre("Bonjour, " + prenom, "Voici l’essentiel de votre activité."));
        ecran.getChildren().add(new HBox(18, stat("Biens publiés", String.valueOf(r.biens()), "building", null),
                stat("Logements occupés", r.logementsOccupes() + " / " + r.logements(), "home", null),
                stat("Encaissé ce mois", Ui.m(r.loyersEncaissesMois()), "banknote", null),
                stat("Loyers en retard", String.valueOf(r.loyersEnRetard()), "alert", r.loyersEnRetard() > 0 ? "refus" : null)));
        Button publier = Composants.bouton(r.biens() == 0 ? "Publier mon premier bien" : "Publier un bien", TypeBouton.PRINCIPAL, "plus");
        publier.setOnAction(e -> publier());
        if (r.biens() == 0) {
            VBox vide = Composants.etatVide("building", "Vous n’avez encore aucun bien",
                    "Publiez un immeuble, une cité, une villa ou un magasin en quelques étapes. Vous pourrez ensuite inviter vos locataires.", publier);
            vide.setPrefWidth(760);
            HBox[] etapes = {Composants.ligneListe("building", "1. Publier un bien", "Immeuble, cité, villa, magasin...", Composants.badge("À faire", Statut.INFO)),
                    Composants.ligneListe("key", "2. Inviter un locataire", "Un code par logement", Composants.badge("À faire", Statut.INFO)),
                    Composants.ligneListe("filecheck", "3. Établir le contrat", "Le locataire l’accepte", Composants.badge("À faire", Statut.INFO))};
            VBox col = new VBox(12, Composants.titreSection("Vos premières étapes"), Composants.liste(etapes));
            col.setPrefWidth(420);
            ecran.getChildren().add(new HBox(36, vide, col));
            return ecran;
        }
        List<HBox> afaire = new ArrayList<>();
        for (CodeInvitationDto k : codes) if (k.statut() == StatutCode.UTILISE)
            afaire.add(Ui.ligneCliquable("key", k.locataire() + " attend votre confirmation", k.bien() + " · " + k.logement(), Composants.badge("À confirmer", Statut.ATTENTE),
                    () -> confirmerLocataire(k)));
        for (ReclamationDto x : reclamations) if (x.statut() == StatutReclamation.ENVOYEE || x.statut() == StatutReclamation.ROUVERTE)
            afaire.add(Ui.ligneCliquable(x.urgente() ? "alert" : "help", "Réclamation : " + x.objet(), x.logement() + " · " + x.auteur(), Ui.badge(x.statut()),
                    () -> c.communs.reclamation(x.id())));
        for (ContratDto k : contrats) if (k.statut() == StatutContrat.PROPOSE)
            afaire.add(Ui.ligneCliquable("filecheck", "Contrat " + k.numero() + " en attente", k.locataire() + " doit l’accepter", Ui.badge(k.statut()), () -> c.communs.contrat(k.id())));
        VBox gauche = Ui.colonne(700, Composants.titreSection("À traiter"), afaire.isEmpty()
                ? Composants.texte("Rien à traiter pour le moment. Tout est à jour.") : Ui.liste(afaire));
        List<HBox> raccourcis = List.of(
                Ui.ligneCliquable("plus", "Publier un bien", null, null, this::publier),
                Ui.ligneCliquable("key", "Inviter un locataire", null, null, () -> inviter(null)),
                Ui.ligneCliquable("users", "Mes locataires", null, null, this::locataires),
                Ui.ligneCliquable("banknote", "Suivi des loyers", null, null, this::loyers),
                Ui.ligneCliquable("wallet", "Compte de réception", null, null, this::compteReception));
        VBox droite = Ui.colonne(440, Composants.titreSection("Raccourcis"), Ui.liste(raccourcis));
        ecran.getChildren().add(new HBox(28, gauche, droite));
        return ecran;
    }

    static VBox stat(String libelle, String valeur, String icone, String variante) {
        VBox v = Composants.statistique(libelle, valeur, icone, null, variante);
        v.setPrefWidth(290);
        HBox.setHgrow(v, Priority.ALWAYS);
        return v;
    }

    void mesBiens() {
        c.onglet("Mes biens");
        c.charger("Mes biens", ServiceGestion::biens, l -> {
            Button publier = Composants.bouton("Publier un bien", TypeBouton.PRINCIPAL, "plus");
            publier.setOnAction(e -> publier());
            if (l.isEmpty()) return new VBox(24, Composants.titre("Mes biens"), Composants.etatVide("building", "Aucun bien publié",
                    "Publiez votre premier bien : immeuble, cité, villa, appartement, studio, chambre, boutique ou magasin.", publier));
            List<HBox> lignes = l.stream().map(b -> Ui.ligneCliquable(Ui.icone(b.type()), b.nom(),
                    Ui.libelle(b.type()) + " · " + b.commune() + (b.quartier() == null ? "" : ", " + b.quartier()) + " · " + b.occupes() + " / " + b.logements() + " logement(s) occupé(s)",
                    Ui.badge(b.statut()), () -> bien(b.id()))).toList();
            return new VBox(24, Composants.barreTitre("Mes biens", publier), Ui.liste(lignes));
        });
    }

    private static final class Brouillon {
        TypeBien type;
        String nom = "", description = "", commune = "", quartier = "", rue = "", precisions = "";
        Integer niveaux;
        final List<LogementSaisie> logements = new ArrayList<>();
        final List<String> photos = new ArrayList<>();
        Integer pieces;
        BigDecimal surface, loyer, charges;
        boolean meuble;
        int caution = 1;
    }

    private static final String[] ETAPES = {"Type", "Description", "Logements", "Adresse", "Photos", "Conditions", "Publier"};

    void publier() {
        c.onglet("Mes biens");
        etape(new Brouillon(), 0);
    }

    private void etape(Brouillon b, int n) {
        Label erreur = Ui.ligneErreur();
        Node contenu;
        Runnable valider;
        switch (n) {
            case 0 -> {
                ToggleGroup groupe = new ToggleGroup();
                FlowPane tuiles = new FlowPane(14, 14);
                String[][] sous = {{"Plusieurs appartements sur des niveaux"}, {"Plusieurs villas dans une cour"}, {"Une maison entière"}, {"Un appartement seul"},
                        {"Une pièce avec cuisine et douche"}, {"Une chambre simple"}, {"Pour un commerce ou des bureaux"}, {"Pour stocker"}};
                TypeBien[] types = TypeBien.values();
                for (int i = 0; i < types.length; i++) {
                    ToggleButton t = Composants.tuile(Ui.libelle(types[i]), sous[i][0], Ui.icone(types[i]), groupe);
                    t.setUserData(types[i]);
                    t.setPrefWidth(270);
                    if (types[i] == b.type) t.setSelected(true);
                    tuiles.getChildren().add(t);
                }
                contenu = new VBox(14, Composants.titreSection("Quel type de bien publiez-vous ?"), tuiles);
                valider = () -> {
                    if (groupe.getSelectedToggle() == null) { Ui.montrer(erreur, "Choisissez le type de bien."); return; }
                    TypeBien t = (TypeBien) groupe.getSelectedToggle().getUserData();
                    if (t != b.type) b.logements.clear();
                    b.type = t;
                    etape(b, 1);
                };
            }
            case 1 -> {
                TextField nom = Ui.saisie("Ex. : Résidence Les Palmiers"); nom.setText(b.nom);
                TextArea description = Ui.zoneTexte("Points forts, environnement, accès...", 4); description.setText(b.description);
                TextField niveaux = Ui.saisie("Ex. : 4"); niveaux.setText(b.niveaux == null ? "" : String.valueOf(b.niveaux));
                VBox f = new VBox(16, Composants.champ("Nom du bien", nom, "building", "Il sert à le reconnaître dans vos listes."),
                        Ui.champ("Description (facultatif)", description, null));
                if (b.type == TypeBien.IMMEUBLE) f.getChildren().add(Composants.champ("Nombre de niveaux", niveaux, null, null));
                f.setMaxWidth(640);
                contenu = f;
                valider = () -> {
                    if (nom.getText().isBlank()) { Ui.montrer(erreur, "Donnez un nom au bien."); return; }
                    b.nom = nom.getText().trim();
                    b.description = description.getText();
                    b.niveaux = Ui.entier(niveaux.getText());
                    etape(b, 2);
                };
            }
            case 2 -> {
                if (Ui.plusieursLogements(b.type)) {
                    VBox liste = new VBox(8);
                    Runnable[] rafraichir = new Runnable[1];
                    rafraichir[0] = () -> {
                        liste.getChildren().clear();
                        for (LogementSaisie l : new ArrayList<>(b.logements)) {
                            Button retirer = Composants.bouton("Retirer", TypeBouton.DANGER_CONTOUR);
                            retirer.setOnAction(e -> { b.logements.remove(l); rafraichir[0].run(); });
                            liste.getChildren().add(Composants.ligneListe("home", l.nom() + (l.etage() == null ? "" : " · " + l.etage()),
                                    (l.nombrePieces() == null ? "" : l.nombrePieces() + " pièce(s) · ") + Ui.m(l.loyerFcfa()) + " / mois"
                                            + (l.meuble() ? " · meublé" : ""), retirer));
                        }
                        if (b.logements.isEmpty()) liste.getChildren().add(Composants.texte("Aucun logement ajouté. Ajoutez-les un par un ci-dessous."));
                    };
                    rafraichir[0].run();
                    TextField nom = Ui.saisie(b.type == TypeBien.CITE ? "Ex. : Villa 3" : "Ex. : Appartement A2");
                    TextField etage = Ui.saisie(b.type == TypeBien.CITE ? "Ex. : Lot B" : "Ex. : 2e étage");
                    TextField pieces = Ui.saisie("Ex. : 3");
                    TextField loyer = Ui.saisie("Ex. : 150000");
                    TextField charges = Ui.saisie("Ex. : 10000");
                    CheckBox meuble = new CheckBox("Meublé");
                    Button ajouter = Composants.bouton("Ajouter ce logement", TypeBouton.SECONDAIRE, "plus");
                    ajouter.setOnAction(e -> {
                        BigDecimal l = Ui.nombre(loyer.getText());
                        if (nom.getText().isBlank()) { Ui.montrer(erreur, "Donnez un nom au logement."); return; }
                        if (l == null || l.signum() <= 0) { Ui.montrer(erreur, "Indiquez le loyer mensuel en FCFA."); return; }
                        if (b.logements.stream().anyMatch(x -> x.nom().equalsIgnoreCase(nom.getText().trim()))) { Ui.montrer(erreur, "Ce nom de logement existe déjà."); return; }
                        b.logements.add(new LogementSaisie(nom.getText().trim(), etage.getText().isBlank() ? null : etage.getText().trim(), Ui.entier(pieces.getText()), null,
                                meuble.isSelected(), l, Ui.nombre(charges.getText()), b.caution));
                        Ui.cacher(erreur);
                        nom.clear(); pieces.clear();
                        rafraichir[0].run();
                    });
                    GridPane grille = new GridPane();
                    grille.setHgap(14);
                    grille.setVgap(10);
                    grille.addRow(0, Composants.champ("Nom", nom, null, null), Composants.champ(b.type == TypeBien.CITE ? "Lot (facultatif)" : "Étage (facultatif)", etage, null, null),
                            Composants.champ("Pièces", pieces, null, null));
                    grille.addRow(1, Composants.champ("Loyer mensuel (FCFA)", loyer, "banknote", null), Composants.champ("Charges (FCFA, facultatif)", charges, null, null),
                            new VBox(meuble));
                    contenu = new HBox(28, Ui.colonne(560, Composants.titreSection("Logements de " + b.nom), liste),
                            Ui.colonne(620, Ui.carte(Composants.titreSection(b.type == TypeBien.CITE ? "Ajouter une villa" : "Ajouter un appartement"), grille, ajouter)));
                    valider = () -> {
                        if (b.logements.isEmpty()) { Ui.montrer(erreur, "Ajoutez au moins un logement."); return; }
                        etape(b, 3);
                    };
                } else {
                    TextField pieces = Ui.saisie("Ex. : 4"); pieces.setText(b.pieces == null ? "" : String.valueOf(b.pieces));
                    TextField surface = Ui.saisie("Ex. : 120"); surface.setText(b.surface == null ? "" : b.surface.toPlainString());
                    CheckBox meuble = new CheckBox("Le logement est meublé");
                    meuble.setSelected(b.meuble);
                    VBox f = new VBox(16, Composants.titreSection("Le logement"), Composants.champ("Nombre de pièces", pieces, null, null),
                            Composants.champ("Surface en m² (facultatif)", surface, null, null), meuble);
                    f.setMaxWidth(520);
                    contenu = f;
                    valider = () -> {
                        b.pieces = Ui.entier(pieces.getText());
                        b.surface = Ui.nombre(surface.getText());
                        b.meuble = meuble.isSelected();
                        etape(b, 3);
                    };
                }
            }
            case 3 -> {
                ComboBox<String> commune = new ComboBox<>();
                commune.getItems().setAll(COMMUNES);
                commune.setEditable(true);
                commune.setPromptText("Choisir ou écrire la commune");
                commune.setMaxWidth(Double.MAX_VALUE);
                commune.getEditor().setText(b.commune);
                TextField quartier = Ui.saisie("Ex. : Angré 8e tranche"); quartier.setText(b.quartier);
                TextField rue = Ui.saisie("Ex. : derrière la pharmacie Sainte-Marie"); rue.setText(b.rue);
                TextField precisions = Ui.saisie("Ex. : portail bleu, 2e maison à gauche"); precisions.setText(b.precisions);
                VBox f = new VBox(16, Ui.champ("Commune", commune, null), Composants.champ("Quartier", quartier, "pin", null),
                        Composants.champ("Rue ou repère", rue, null, null), Composants.champ("Précisions (facultatif)", precisions, null, null));
                f.setMaxWidth(640);
                contenu = new HBox(28, f, Composants.zoneImage(420, 280, "pin", b.nom));
                valider = () -> {
                    String co = commune.getEditor().getText();
                    if (co == null || co.isBlank()) { Ui.montrer(erreur, "Indiquez la commune."); return; }
                    b.commune = co.trim(); b.quartier = quartier.getText(); b.rue = rue.getText(); b.precisions = precisions.getText();
                    etape(b, 4);
                };
            }
            case 4 -> {
                FlowPane galerie = new FlowPane(12, 12);
                Runnable[] rafraichir = new Runnable[1];
                rafraichir[0] = () -> {
                    galerie.getChildren().clear();
                    for (String p : new ArrayList<>(b.photos)) {
                        Button retirer = Composants.bouton("Retirer", TypeBouton.DANGER_CONTOUR);
                        retirer.setOnAction(e -> { b.photos.remove(p); rafraichir[0].run(); });
                        VBox v = new VBox(6, Ui.vignette(p, 220, 150), retirer);
                        galerie.getChildren().add(v);
                    }
                    if (b.photos.size() < 6) {
                        Button ajouter = Composants.bouton("Ajouter une photo", TypeBouton.SECONDAIRE, "camera");
                        ajouter.setOnAction(e -> {
                            try {
                                String p = Ui.choisirPhoto(c.fenetre());
                                if (p != null) { b.photos.add(p); rafraichir[0].run(); }
                            } catch (ServiceException ex) { Ui.montrer(erreur, ex.getMessage()); }
                        });
                        StackPane zone = Composants.zoneImage(220, 150, "camera", (6 - b.photos.size()) + " photo(s) possible(s)");
                        galerie.getChildren().add(new VBox(6, zone, ajouter));
                    }
                };
                rafraichir[0].run();
                contenu = new VBox(14, Composants.titreSection("Photos du bien (6 au plus)"),
                        Composants.texte("Les photos sont réduites automatiquement. Vous pourrez en ajouter plus tard depuis le bien."), galerie);
                valider = () -> etape(b, 5);
            }
            case 5 -> {
                ToggleGroup caution = new ToggleGroup();
                HBox choixCaution = new HBox(12);
                for (int i = 0; i <= 2; i++) {
                    ToggleButton t = Composants.tuile(i == 0 ? "Sans caution" : i + " mois", i == 0 ? null : "de loyer", "wallet", caution);
                    t.setUserData(i);
                    if (i == b.caution) t.setSelected(true);
                    choixCaution.getChildren().add(t);
                }
                Composants.groupeObligatoire(caution);
                VBox f = new VBox(16);
                TextField loyer = Ui.saisie("Ex. : 250000");
                TextField charges = Ui.saisie("Ex. : 15000");
                if (!Ui.plusieursLogements(b.type)) {
                    loyer.setText(b.loyer == null ? "" : b.loyer.toPlainString());
                    charges.setText(b.charges == null ? "" : b.charges.toPlainString());
                    f.getChildren().addAll(Composants.champ("Loyer mensuel (FCFA)", loyer, "banknote", null),
                            Composants.champ("Charges mensuelles (FCFA, facultatif)", charges, null, "Eau, gardiennage, entretien..."));
                } else {
                    f.getChildren().add(Composants.texte("Les loyers sont ceux de chaque logement (étape 3). Choisissez la caution demandée."));
                }
                f.getChildren().addAll(Composants.titreSection("Caution"), choixCaution,
                        Composants.bandeau("La caution ne peut pas dépasser 2 mois de loyer.", false));
                f.setMaxWidth(760);
                contenu = f;
                valider = () -> {
                    b.caution = caution.getSelectedToggle() == null ? 0 : (Integer) caution.getSelectedToggle().getUserData();
                    if (!Ui.plusieursLogements(b.type)) {
                        BigDecimal l = Ui.nombre(loyer.getText());
                        if (l == null || l.signum() <= 0) { Ui.montrer(erreur, "Indiquez le loyer mensuel en FCFA."); return; }
                        b.loyer = l;
                        b.charges = Ui.nombre(charges.getText());
                    } else {
                        List<LogementSaisie> l = new ArrayList<>();
                        for (LogementSaisie x : b.logements) l.add(new LogementSaisie(x.nom(), x.etage(), x.nombrePieces(), x.surfaceM2(), x.meuble(), x.loyerFcfa(), x.chargesFcfa(), b.caution));
                        b.logements.clear();
                        b.logements.addAll(l);
                    }
                    etape(b, 6);
                };
            }
            default -> {
                List<LogementSaisie> logements = Ui.plusieursLogements(b.type) ? b.logements
                        : List.of(new LogementSaisie(Ui.libelle(b.type), null, b.pieces, b.surface, b.meuble, b.loyer, b.charges, b.caution));
                VBox infos = Composants.lignesInfos(200, new Object[][] {
                        {"Type", Ui.libelle(b.type)}, {"Nom", b.nom},
                        {"Adresse", b.commune + (b.quartier.isBlank() ? "" : ", " + b.quartier) + (b.rue.isBlank() ? "" : " · " + b.rue)},
                        {"Logements", String.valueOf(logements.size())}, {"Photos", String.valueOf(b.photos.size())},
                        {"Caution", b.caution == 0 ? "Sans caution" : b.caution + " mois de loyer"}});
                List<HBox> lignes = logements.stream().map(l -> Composants.ligneListe("home", l.nom(),
                        (l.nombrePieces() == null ? "" : l.nombrePieces() + " pièce(s) · ") + (l.meuble() ? "meublé · " : "") + "charges " + Ui.m(l.chargesFcfa()),
                        Composants.badge(Ui.m(l.loyerFcfa()), Statut.INFO))).toList();
                HBox photos = new HBox(10);
                for (String p : b.photos) photos.getChildren().add(Ui.vignette(p, 120, 84));
                contenu = new HBox(28, Ui.colonne(560, Ui.carte(Composants.titreSection("Récapitulatif"), infos), photos),
                        Ui.colonne(560, Composants.titreSection("Logements"), Ui.liste(lignes)));
                valider = null;
            }
        }
        Button precedent = Composants.bouton(n == 0 ? "Annuler" : "Précédent", TypeBouton.SECONDAIRE);
        precedent.setOnAction(e -> { if (n == 0) mesBiens(); else etape(b, n - 1); });
        Button suivant;
        if (n < 6) {
            suivant = Composants.bouton("Continuer", TypeBouton.PRINCIPAL);
            suivant.setOnAction(e -> valider.run());
        } else {
            suivant = Composants.bouton("Publier le bien", TypeBouton.PRINCIPAL, "check");
            suivant.setOnAction(e -> {
                List<LogementSaisie> logements = Ui.plusieursLogements(b.type) ? b.logements
                        : List.of(new LogementSaisie(Ui.libelle(b.type), null, b.pieces, b.surface, b.meuble, b.loyer, b.charges, b.caution));
                BienSaisie s = new BienSaisie(b.type, b.nom, b.description, b.niveaux, b.commune, b.quartier, b.rue, b.precisions, logements, b.photos);
                Ui.agir(suivant_(e), erreur, () -> ServiceGestion.publier(s), (BienDetail d) -> bienPublie(d));
            });
        }
        VBox ecran = new VBox(22, Composants.titre("Publier un bien", "Étape " + (n + 1) + " sur 7 · " + ETAPES[n]), Composants.etapes(n, ETAPES),
                contenu, erreur, Composants.piedEcran(precedent, suivant));
        ecran.getStyleClass().add("assistant");
        c.afficher(ecran);
    }

    private static Button suivant_(ActionEvent e) { return (Button) e.getSource(); }

    private void bienPublie(BienDetail d) {
        Button inviter = Composants.bouton("Inviter un locataire", TypeBouton.PRINCIPAL, "key");
        inviter.setOnAction(e -> inviter(d.logements().isEmpty() ? null : d.logements().get(0).id()));
        Button voir = Composants.bouton("Voir le bien", TypeBouton.SECONDAIRE);
        voir.setOnAction(e -> bien(d.id()));
        VBox v = Composants.etatVide("check", "« " + d.nom() + " » est publié",
                d.logements().size() + " logement(s) prêt(s). Créez un code d’invitation pour chaque locataire : il le saisit dans son espace pour rejoindre le logement.", inviter);
        v.getChildren().add(voir);
        c.afficher(new VBox(24, Composants.titre("Bien publié"), v));
    }

    void bien(long id) {
        c.onglet("Mes biens");
        c.charger("Bien", () -> ServiceGestion.bien(id), this::ecranBien);
    }

    private Parent ecranBien(BienDetail b) {
        Label message = Ui.ligneErreur();
        HBox photos = new HBox(12);
        for (PhotoDto p : b.photos()) {
            Button retirer = Composants.bouton("Retirer", TypeBouton.DANGER_CONTOUR);
            retirer.setOnAction(e -> Ui.agir(retirer, message, () -> ServiceGestion.supprimerPhoto(p.id()), (BienDetail d) -> c.afficher(ecranBien(d))));
            photos.getChildren().add(new VBox(6, Ui.vignette(p.donnees(), 200, 140), retirer));
        }
        if (b.photos().size() < 6) {
            Button ajouter = Composants.bouton("Ajouter une photo", TypeBouton.SECONDAIRE, "camera");
            ajouter.setOnAction(e -> {
                try {
                    String p = Ui.choisirPhoto(c.fenetre());
                    if (p != null) Ui.agir(ajouter, message, () -> ServiceGestion.ajouterPhoto(b.id(), p), (BienDetail d) -> c.afficher(ecranBien(d)));
                } catch (ServiceException ex) { Ui.montrer(message, ex.getMessage()); }
            });
            photos.getChildren().add(new VBox(6, Composants.zoneImage(200, 140, "camera", null), ajouter));
        }
        ScrollPane defil = new ScrollPane(photos);
        defil.setFitToHeight(true);
        defil.setPrefHeight(200);
        defil.getStyleClass().add("defilement");
        VBox infos = Composants.lignesInfos(180, new Object[][] {
                {"Statut", Ui.badge(b.statut())}, {"Type", Ui.libelle(b.type())},
                {"Adresse", b.commune() + (b.quartier() == null ? "" : ", " + b.quartier()) + (b.rueRepere() == null ? "" : " · " + b.rueRepere())},
                {"Précisions", b.precisions() == null ? "—" : b.precisions()},
                {"Niveaux", b.nombreNiveaux() == null ? "—" : String.valueOf(b.nombreNiveaux())},
                {"Publié le", Ui.date(b.publieLe())},
                {"Titre de propriété", b.proprieteExaminee() ? Composants.badge("Vérifié", Statut.PAYE) : Composants.badge("Non vérifié", Statut.ATTENTE)}});
        List<HBox> lignes = new ArrayList<>();
        for (LogementDto l : b.logements()) {
            HBox actions = new HBox(8);
            actions.setAlignment(Pos.CENTER_RIGHT);
            actions.getChildren().add(Ui.badge(l.statut()));
            if (l.statut() == StatutLogement.LIBRE && b.statut() == StatutBien.PUBLIE) {
                Button inviter = Composants.bouton("Inviter", TypeBouton.SECONDAIRE, "key");
                inviter.setOnAction(e -> inviter(l.id()));
                actions.getChildren().add(inviter);
            } else if (l.contratId() != null) {
                Button contrat = Composants.bouton("Contrat", TypeBouton.SECONDAIRE, "filecheck");
                contrat.setOnAction(e -> c.communs.contrat(l.contratId()));
                actions.getChildren().add(contrat);
            } else if (l.locataireId() != null) {
                Button contrat = Composants.bouton("Établir le contrat", TypeBouton.PLEIN, "filecheck");
                contrat.setOnAction(e -> etablirContrat(l, l.locataireId(), l.locataire()));
                actions.getChildren().add(contrat);
            }
            lignes.add(Composants.ligneListe("home", l.nom() + (l.etage() == null ? "" : " · " + l.etage()),
                    Ui.m(l.loyerFcfa()) + " / mois" + (l.chargesFcfa() != null && l.chargesFcfa().signum() > 0 ? " + " + Ui.m(l.chargesFcfa()) + " de charges" : "")
                            + (l.locataire() != null ? " · " + l.locataire() : ""), actions));
        }
        HBox actionsBien = Ui.rangee();
        if (Ui.plusieursLogements(b.type())) {
            Button ajouter = Composants.bouton("Ajouter un logement", TypeBouton.SECONDAIRE, "plus");
            ajouter.setOnAction(e -> ajouterLogement(b));
            actionsBien.getChildren().add(ajouter);
        }
        if (b.statut() == StatutBien.PUBLIE) {
            Button retirer = Composants.bouton("Retirer le bien", TypeBouton.DANGER_CONTOUR);
            retirer.setOnAction(e -> {
                FenetreConfirmation f = new FenetreConfirmation("Retirer « " + b.nom() + " » ?")
                        .avertissement("Il ne sera plus proposé. Impossible si un logement est occupé.").boutonConfirmer("Retirer", null);
                f.surConfirmer(() -> Ui.agir(retirer, message, () -> ServiceGestion.retirer(b.id()), (BienDetail d) -> c.afficher(ecranBien(d))));
                c.confirmer(f);
            });
            actionsBien.getChildren().add(retirer);
        } else {
            Button republier = Composants.bouton("Publier à nouveau", TypeBouton.PRINCIPAL);
            republier.setOnAction(e -> Ui.agir(republier, message, () -> ServiceGestion.republier(b.id()), (BienDetail d) -> c.afficher(ecranBien(d))));
            actionsBien.getChildren().add(republier);
        }
        Label description = new Label(b.description() == null ? "" : b.description());
        description.setWrapText(true);
        return new VBox(20, Ui.retour("Mes biens", this::mesBiens), Composants.titre(b.nom(), Ui.libelle(b.type()) + " · " + b.commune()), defil,
                new HBox(28, Ui.colonne(460, Ui.carte(infos, description), actionsBien, message),
                        Ui.colonne(700, Composants.titreSection(b.type() == TypeBien.CITE ? "Villas" : "Logements"), Ui.liste(lignes))));
    }

    private void ajouterLogement(BienDetail b) {
        TextField nom = Ui.saisie("Ex. : Appartement B3");
        TextField etage = Ui.saisie("Facultatif");
        TextField pieces = Ui.saisie("Ex. : 2");
        TextField loyer = Ui.saisie("Ex. : 120000");
        TextField charges = Ui.saisie("Ex. : 5000");
        ComboBox<Integer> caution = Ui.liste("Caution", List.of(0, 1, 2), i -> i == 0 ? "Sans caution" : i + " mois");
        caution.setValue(1);
        CheckBox meuble = new CheckBox("Meublé");
        Label erreur = Ui.ligneErreur();
        Button ajouter = Composants.bouton("Ajouter", TypeBouton.PRINCIPAL, "plus");
        ajouter.setOnAction(e -> {
            BigDecimal l = Ui.nombre(loyer.getText());
            if (nom.getText().isBlank() || l == null) { Ui.montrer(erreur, "Indiquez au moins le nom et le loyer."); return; }
            Ui.agir(ajouter, erreur, () -> ServiceGestion.ajouterLogement(b.id(), new LogementSaisie(nom.getText(), etage.getText().isBlank() ? null : etage.getText(),
                    Ui.entier(pieces.getText()), null, meuble.isSelected(), l, Ui.nombre(charges.getText()), caution.getValue())), (BienDetail d) -> c.afficher(ecranBien(d)));
        });
        VBox f = Ui.carte(Composants.champ("Nom", nom, null, null), Composants.champ("Étage ou lot", etage, null, null), Composants.champ("Pièces", pieces, null, null),
                Composants.champ("Loyer mensuel (FCFA)", loyer, "banknote", null), Composants.champ("Charges (FCFA)", charges, null, null),
                Ui.champ("Caution", caution, null), meuble, erreur, ajouter);
        f.setMaxWidth(560);
        c.afficher(new VBox(20, Ui.retour(b.nom(), () -> bien(b.id())), Composants.titre("Ajouter un logement", b.nom()), f));
    }

    void inviter(Long logementId) {
        c.onglet("Mes biens");
        c.charger("Inviter un locataire", ServiceGestion::logements, logements -> {
            List<LogementDto> libres = logements.stream().filter(l -> l.statut() == StatutLogement.LIBRE).toList();
            if (libres.isEmpty()) {
                Button publier = Composants.bouton("Publier un bien", TypeBouton.PRINCIPAL, "plus");
                publier.setOnAction(e -> publier());
                return new VBox(24, Composants.titre("Inviter un locataire"), Composants.etatVide("key", "Aucun logement libre",
                        "Tous vos logements sont occupés, ou vous n’avez pas encore publié de bien.", publier));
            }
            ComboBox<LogementDto> choix = Ui.liste("Choisir le logement", libres, l -> l.bienNom() + " · " + l.nom() + " · " + Ui.m(l.loyerFcfa()));
            libres.stream().filter(l -> logementId != null && l.id() == logementId).findFirst().ifPresent(choix::setValue);
            TextField destinataire = Ui.saisie("Ex. : Awa Koné (facultatif)");
            Label erreur = Ui.ligneErreur();
            Button creer = Composants.bouton("Créer le code", TypeBouton.PRINCIPAL, "key");
            creer.setOnAction(e -> {
                LogementDto l = choix.getValue();
                if (l == null) { Ui.montrer(erreur, "Choisissez le logement."); return; }
                FenetreConfirmation f = new FenetreConfirmation("Créer un code pour ce logement ?")
                        .ajouterLigne("Bien", l.bienNom()).ajouterLigne("Logement", l.nom()).ajouterLigne("Loyer", Ui.m(l.loyerFcfa()) + " / mois")
                        .ajouterLigne("Pour", destinataire.getText().isBlank() ? "Non précisé" : destinataire.getText())
                        .avertissement("Le code est valable 7 jours. Un ancien code non utilisé pour ce logement est annulé.")
                        .boutonConfirmer("Créer le code", "key");
                f.surConfirmer(() -> Ui.agir(creer, erreur, () -> ServiceGestion.inviter(l.id(), destinataire.getText()), this::codeCree));
                c.confirmer(f);
            });
            VBox f = Ui.carte(Ui.champ("Logement", choix, "Seuls les logements libres sont proposés."),
                    Composants.champ("Pour qui ? (facultatif)", destinataire, "user", "Pour vous souvenir à qui vous l’avez donné."), erreur, creer);
            f.setMaxWidth(640);
            Button codes = Composants.bouton("Voir tous mes codes", TypeBouton.SECONDAIRE);
            codes.setOnAction(e -> codes());
            return new VBox(24, Composants.barreTitre("Inviter un locataire", codes),
                    Composants.bandeau("Un code par logement : le locataire le saisit dans son espace, puis vous confirmez son arrivée.", false), f);
        });
    }

    private void codeCree(CodeInvitationDto k) {
        VBox bloc = Composants.blocCode(k.code(), k.bien() + " · " + k.logement(), "Valable jusqu’au " + Ui.dateHeure(k.expireLe()));
        Button copier = Composants.bouton("Copier le code", TypeBouton.SECONDAIRE, "copy");
        copier.setOnAction(e -> {
            ClipboardContent cc = new ClipboardContent();
            cc.putString(k.code());
            Clipboard.getSystemClipboard().setContent(cc);
            copier.setText("Code copié");
        });
        Button codes = Composants.bouton("Voir mes codes", TypeBouton.PRINCIPAL);
        codes.setOnAction(e -> codes());
        bloc.setMaxWidth(560);
        c.afficher(new VBox(24, Composants.titre("Code créé", "Donnez ce code à votre locataire (SMS, WhatsApp, de vive voix)."), bloc, Ui.rangee(copier, codes)));
    }

    void codes() {
        c.onglet("Mes biens");
        c.charger("Codes d’invitation", ServiceGestion::codes, l -> {
            Label message = Ui.ligneErreur();
            List<HBox> lignes = new ArrayList<>();
            for (CodeInvitationDto k : l) {
                HBox d = new HBox(8);
                d.setAlignment(Pos.CENTER_RIGHT);
                d.getChildren().add(Ui.badge(k.statut()));
                if (k.statut() == StatutCode.UTILISE) {
                    Button voir = Composants.bouton("Confirmer", TypeBouton.PLEIN);
                    voir.setOnAction(e -> confirmerLocataire(k));
                    d.getChildren().add(voir);
                } else if (k.statut() == StatutCode.CREE) {
                    Button annuler = Composants.bouton("Annuler", TypeBouton.DANGER_CONTOUR);
                    annuler.setOnAction(e -> Ui.agir(annuler, message, () -> ServiceGestion.annulerCode(k.id()), x -> codes()));
                    d.getChildren().add(annuler);
                }
                String qui = k.locataire() != null ? "Utilisé par " + k.locataire() : (k.destinataire() != null ? "Pour " + k.destinataire() : "Destinataire non précisé");
                lignes.add(Composants.ligneListe("key", k.code() + " · " + k.bien() + " · " + k.logement(),
                        qui + " · créé le " + Ui.date(k.creeLe()) + " · valable jusqu’au " + Ui.date(k.expireLe()), d));
            }
            Button nouveau = Composants.bouton("Nouveau code", TypeBouton.PRINCIPAL, "plus");
            nouveau.setOnAction(e -> inviter(null));
            return new VBox(24, Composants.barreTitre("Codes d’invitation", nouveau), message,
                    lignes.isEmpty() ? Ui.vide("key", "Aucun code", "Créez un code pour inviter un locataire dans un logement libre.") : Ui.liste(lignes));
        });
    }

    void confirmerLocataire(CodeInvitationDto k) {
        Label erreur = Ui.ligneErreur();
        VBox infos = Composants.lignesInfos(200, new Object[][] {
                {"Locataire", k.locataire()}, {"Téléphone", Ui.tel(k.locataireTelephone())},
                {"Logement", k.bien() + " · " + k.logement()}, {"Code utilisé", k.code()}, {"Le", Ui.dateHeure(k.utiliseLe())}});
        Button confirmer = Composants.bouton("Confirmer ce locataire", TypeBouton.PRINCIPAL, "check");
        confirmer.setOnAction(e -> Ui.agir(confirmer, erreur, () -> ServiceGestion.confirmerLocataire(k.id()), x -> locataires()));
        Button refuser = Composants.bouton("Ce n’est pas mon locataire", TypeBouton.DANGER_CONTOUR);
        refuser.setOnAction(e -> {
            FenetreConfirmation f = new FenetreConfirmation("Refuser " + k.locataire() + " ?").avertissement("Il sera prévenu. Le logement reste libre.")
                    .boutonConfirmer("Refuser", null);
            f.surConfirmer(() -> Ui.agir(refuser, erreur, () -> ServiceGestion.refuserLocataire(k.id()), x -> codes()));
            c.confirmer(f);
        });
        VBox carte = Ui.carte(infos, Composants.bandeau("Vérifiez que c’est bien la personne à qui vous avez donné le code. "
                + "Une fois confirmé, le logement passe « occupé » et une conversation s’ouvre avec lui.", false), erreur, Ui.rangee(refuser, confirmer));
        carte.setMaxWidth(720);
        c.afficher(new VBox(24, Ui.retour("Codes d’invitation", this::codes), Composants.titre("Confirmer un locataire"), carte));
    }

    void locataires() {
        c.onglet("Profil");
        c.charger("Mes locataires", ServiceGestion::locataires, l -> {
            List<HBox> lignes = l.stream().map(t -> Ui.ligneCliquable("user", t.nom(), t.bien() + " · " + t.logement() + " · " + Ui.tel(t.telephone()),
                    t.contratStatut() == null ? Composants.badge("Sans contrat", Statut.ATTENTE) : Ui.badge(t.contratStatut()), () -> ficheLocataire(t))).toList();
            return new VBox(24, Ui.retour("Mon profil", () -> c.communs.profil()), Composants.titre("Mes locataires"),
                    lignes.isEmpty() ? Ui.vide("users", "Aucun locataire confirmé", "Invitez un locataire avec un code, puis confirmez-le.") : Ui.liste(lignes));
        });
    }

    private void ficheLocataire(LocataireDto t) {
        VBox infos = Composants.lignesInfos(200, new Object[][] {
                {"Nom", t.nom()}, {"Téléphone", Ui.tel(t.telephone())}, {"E-mail", t.email() == null ? "—" : t.email()},
                {"Pièce d’identité", t.pieceExaminee() ? Composants.badge("Vérifiée", Statut.PAYE) : Composants.badge("Non vérifiée", Statut.ATTENTE)},
                {"Logement", t.bien() + " · " + t.logement()},
                {"Contrat", t.contratStatut() == null ? Composants.badge("Aucun", Statut.ATTENTE) : Ui.badge(t.contratStatut())}});
        HBox actions = Ui.rangee();
        boolean contratActif = t.contratStatut() == StatutContrat.PROPOSE || t.contratStatut() == StatutContrat.ACCEPTE;
        if (!contratActif) {
            Button etablir = Composants.bouton("Établir le contrat", TypeBouton.PRINCIPAL, "filecheck");
            etablir.setOnAction(e -> Taches.lancer(ServiceGestion::logements, (List<LogementDto> ls) -> ls.stream().filter(x -> x.id() == t.logementId()).findFirst()
                    .ifPresent(x -> etablirContrat(x, t.id(), t.nom())), ex -> { }));
            actions.getChildren().add(etablir);
        }
        if (t.contratId() != null) {
            Button voir = Composants.bouton("Voir le contrat", TypeBouton.SECONDAIRE, "filecheck");
            voir.setOnAction(e -> c.communs.contrat(t.contratId()));
            actions.getChildren().add(voir);
        }
        Button message = Composants.bouton("Envoyer un message", TypeBouton.SECONDAIRE, "message");
        message.setOnAction(e -> c.communs.messagerie(null));
        actions.getChildren().add(message);
        VBox carte = Ui.carte(infos);
        carte.setMaxWidth(760);
        c.afficher(new VBox(24, Ui.retour("Mes locataires", this::locataires), Composants.titre(t.nom(), "Fiche locataire"), carte, actions));
    }

    void etablirContrat(LogementDto l, long locataireId, String locataire) {
        DatePicker debut = new DatePicker(LocalDate.now().withDayOfMonth(1).plusMonths(1));
        TextField duree = Ui.saisie("Ex. : 12"); duree.setText("12");
        TextField loyer = Ui.saisie("FCFA"); loyer.setText(l.loyerFcfa().toPlainString());
        TextField charges = Ui.saisie("FCFA"); charges.setText(l.chargesFcfa() == null ? "0" : l.chargesFcfa().toPlainString());
        TextField jour = Ui.saisie("1 à 28"); jour.setText("5");
        TextField caution = Ui.saisie("FCFA"); caution.setText(l.loyerFcfa().multiply(BigDecimal.valueOf(l.cautionMois())).toPlainString());
        Label erreur = Ui.ligneErreur();
        Button envoyer = Composants.bouton("Vérifier et envoyer", TypeBouton.PRINCIPAL, "send");
        envoyer.setOnAction(e -> {
            Integer d = Ui.entier(duree.getText()), j = Ui.entier(jour.getText());
            BigDecimal lo = Ui.nombre(loyer.getText()), ch = Ui.nombre(charges.getText()), ca = Ui.nombre(caution.getText());
            if (debut.getValue() == null) { Ui.montrer(erreur, "Indiquez la date de début."); return; }
            if (d == null || d < 1) { Ui.montrer(erreur, "Indiquez la durée en mois."); return; }
            if (lo == null || lo.signum() <= 0) { Ui.montrer(erreur, "Indiquez le loyer."); return; }
            if (j == null || j < 1 || j > 28) { Ui.montrer(erreur, "Le jour d’échéance va de 1 à 28."); return; }
            if (ca != null && ca.compareTo(lo.multiply(BigDecimal.valueOf(2))) > 0) { Ui.montrer(erreur, "La caution ne peut pas dépasser 2 mois de loyer."); return; }
            ContratSaisie s = new ContratSaisie(l.id(), locataireId, debut.getValue(), d, lo, ch == null ? BigDecimal.ZERO : ch, j, ca == null ? BigDecimal.ZERO : ca);
            FenetreConfirmation f = new FenetreConfirmation("Envoyer ce contrat à " + locataire + " ?")
                    .ajouterLigne("Logement", l.bienNom() + " · " + l.nom()).ajouterLigne("Début", Ui.date(s.debut())).ajouterLigne("Durée", d + " mois")
                    .ajouterLigne("Loyer + charges", Ui.m(lo) + " + " + Ui.m(s.chargesFcfa())).ajouterLigne("Échéance", "le " + j + " du mois")
                    .ajouterLigne("Caution", Ui.m(s.cautionFcfa()))
                    .avertissement("Le locataire reçoit le contrat et doit l’accepter. Les échéances sont créées à l’acceptation.")
                    .boutonConfirmer("Envoyer le contrat", "send");
            f.surConfirmer(() -> Ui.agir(envoyer, erreur, () -> ServiceGestion.etablirContrat(s), (ContratDto k) -> c.communs.contrat(k.id())));
            c.confirmer(f);
        });
        GridPane g = new GridPane();
        g.setHgap(18);
        g.setVgap(12);
        g.addRow(0, Ui.champ("Date de début", debut, null), Composants.champ("Durée (mois)", duree, "calendar", null));
        g.addRow(1, Composants.champ("Loyer mensuel (FCFA)", loyer, "banknote", null), Composants.champ("Charges mensuelles (FCFA)", charges, null, null));
        g.addRow(2, Composants.champ("Jour d’échéance", jour, "calendar", "Le loyer est à payer avant ce jour."),
                Composants.champ("Caution (FCFA)", caution, "wallet", "2 mois de loyer au plus."));
        VBox carte = Ui.carte(Composants.lignesInfos(160, new Object[][] {{"Logement", l.bienNom() + " · " + l.nom()}, {"Locataire", locataire}}), g, erreur, envoyer);
        carte.setMaxWidth(820);
        c.afficher(new VBox(24, Ui.retour("Mes biens", this::mesBiens), Composants.titre("Établir un contrat", "Proposez les conditions ; le locataire les accepte dans son espace."), carte));
    }

    private record DonneesLoyers(List<EcheanceDto> echeances, List<PaiementDto> paiements) { }

    void loyers() {
        c.onglet("Loyers");
        c.charger("Loyers", () -> new DonneesLoyers(ServiceGestion.echeances(null), ServiceGestion.paiements()),
                d -> ecranLoyers(d.echeances(), d.paiements()));
    }

    private Parent ecranLoyers(List<EcheanceDto> echeances, List<PaiementDto> paiements) {
        String mois = LocalDate.now(Ui.ABIDJAN).toString().substring(0, 7);
        long encaisse = paiements.stream().filter(p -> p.statut() == StatutPaiement.VALIDE && p.valideLe() != null
                && Ui.date(p.valideLe()).endsWith(mois.substring(5) + "/" + mois.substring(0, 4))).mapToLong(p -> p.montantFcfa().longValue()).sum();
        long retard = echeances.stream().filter(e -> e.statut() == StatutEcheance.EN_RETARD).mapToLong(e -> e.montantFcfa().longValue()).sum();
        long attendu = echeances.stream().filter(e -> e.periode().equals(mois)).mapToLong(e -> e.montantFcfa().longValue()).sum();
        HBox chiffres = new HBox(18, stat("Encaissé ce mois", Formats.montant(encaisse), "banknote", null), stat("Attendu ce mois", Formats.montant(attendu), "calendar", null),
                stat("En retard", Formats.montant(retard), "alert", retard > 0 ? "refus" : null));
        ToggleGroup onglets = new ToggleGroup();
        HBox barre = Composants.barreOnglets(onglets, "Échéances", "Paiements reçus");
        VBox zone = new VBox(12);
        Runnable afficher = () -> {
            boolean ech = "Échéances".equals(onglets.getSelectedToggle().getUserData());
            List<HBox> lignes = ech ? echeances.stream().filter(e -> e.statut() != StatutEcheance.A_VENIR || e.periode().compareTo(mois) <= 0)
                    .map(e -> e.paiementId() != null
                            ? Ui.ligneCliquable("calendar", e.locataire() + " · " + Ui.periode(e.periode()), e.logement() + " · avant le " + Ui.date(e.dateLimite()),
                                Ui.rangee(Composants.legende(Ui.m(e.montantFcfa())), Ui.badge(e.statut())), () -> c.communs.paiement(e.paiementId()))
                            : Composants.ligneListe("calendar", e.locataire() + " · " + Ui.periode(e.periode()), e.logement() + " · avant le " + Ui.date(e.dateLimite()),
                                Ui.rangee(Composants.legende(Ui.m(e.montantFcfa())), Ui.badge(e.statut())))).toList()
                    : paiements.stream().map(p -> Ui.ligneCliquable("banknote", p.locataire() + " · " + (p.type() == TypePaiement.LOYER ? Ui.periode(p.periode()) : "Caution"),
                            p.logement() + " · " + Ui.dateHeure(p.valideLe() != null ? p.valideLe() : p.initieLe()) + " · " + Ui.libelle(p.operateur()),
                            Ui.rangee(Composants.legende(Ui.m(p.montantFcfa())), Ui.badge(p.statut())), () -> c.communs.paiement(p.id()))).toList();
            zone.getChildren().setAll(lignes.isEmpty() ? Ui.vide("banknote", ech ? "Aucune échéance" : "Aucun paiement",
                    "Les échéances apparaissent quand un locataire accepte son contrat.") : Ui.liste(lignes));
        };
        onglets.selectedToggleProperty().addListener((o, a, n) -> { if (n != null) afficher.run(); });
        afficher.run();
        Button recus = Composants.bouton("Reçus et quittances", TypeBouton.SECONDAIRE, "file");
        recus.setOnAction(e -> c.communs.recus());
        return new VBox(24, Composants.barreTitre("Suivi des loyers", recus), chiffres, barre, zone);
    }

    void compteReception() {
        c.onglet("Profil");
        c.charger("Compte de réception", ServiceGestion::compteReception, this::ecranCompte);
    }

    private Parent ecranCompte(CompteReceptionDto actuel) {
        ToggleGroup op = new ToggleGroup();
        HBox tuiles = tuilesOperateurs(op, actuel == null ? null : actuel.operateur());
        TextField numero = Ui.saisie("07 00 00 00 00"); numero.setText(actuel == null ? "" : actuel.numero());
        TextField titulaire = Ui.saisie("Nom du titulaire du compte");
        titulaire.setText(actuel != null ? actuel.titulaire() : Session.profil() == null ? "" : Session.profil().prenom() + " " + Session.profil().nom());
        Label erreur = Ui.ligneErreur();
        Button enregistrer = Composants.bouton("Enregistrer", TypeBouton.PRINCIPAL, "check");
        enregistrer.setOnAction(e -> {
            if (op.getSelectedToggle() == null) { Ui.montrer(erreur, "Choisissez l’opérateur."); return; }
            if (!Formats.telephoneValide(numero.getText())) { Ui.montrer(erreur, "Le numéro doit avoir 10 chiffres."); return; }
            Operateur o = (Operateur) op.getSelectedToggle().getUserData();
            String n = numero.getText().replaceAll("\\D", "");
            FenetreConfirmation f = new FenetreConfirmation("Recevoir vos loyers sur ce compte ?")
                    .ajouterLigne("Opérateur", Ui.libelle(o)).ajouterLigne("Numéro", Formats.telephone(n)).ajouterLigne("Titulaire", titulaire.getText())
                    .avertissement("Vérifiez bien le numéro : c’est là que vos locataires vous paieront.").boutonConfirmer("Confirmer le compte", "check");
            f.surConfirmer(() -> Ui.agir(enregistrer, erreur, () -> ServiceGestion.enregistrerCompte(new CompteReceptionDto(null, o, n, titulaire.getText(), true, null)),
                    r -> compteReception()));
            c.confirmer(f);
        });
        VBox etat = actuel == null ? new VBox(Composants.bandeau("Aucun compte enregistré. Ajoutez-en un pour recevoir vos loyers.", true))
                : Ui.carte(Composants.titreSection("Compte actuel"), Composants.lignesInfos(160, new Object[][] {
                        {"Opérateur", Ui.libelle(actuel.operateur())}, {"Numéro", Ui.tel(actuel.numero())}, {"Titulaire", actuel.titulaire()},
                        {"Depuis le", Ui.date(actuel.enregistreLe())}}));
        VBox form = Ui.carte(Composants.titreSection(actuel == null ? "Ajouter un compte" : "Changer de compte"), tuiles,
                Composants.champ("Numéro Mobile Money", numero, "phone", null), Composants.champ("Titulaire", titulaire, "user", null), erreur, enregistrer);
        return new VBox(24, Ui.retour("Mon profil", () -> c.communs.profil()), Composants.titre("Compte de réception des loyers"),
                new HBox(28, Ui.colonne(460, etat), Ui.colonne(700, form)));
    }

    static HBox tuilesOperateurs(ToggleGroup groupe, Operateur choisi) {
        HBox h = new HBox(12);
        for (Operateur o : Operateur.values()) {
            ToggleButton t = Composants.tuile(Ui.libelle(o), null, "wallet", groupe);
            t.setUserData(o);
            t.setPrefWidth(160);
            if (o == choisi) t.setSelected(true);
            h.getChildren().add(t);
        }
        Composants.groupeObligatoire(groupe);
        return h;
    }

    private record DonneesAbonnement(AbonnementDto abonnement, List<PlanDto> plans) { }

    void abonnement() {
        c.onglet("Profil");
        c.charger("Abonnement", () -> new DonneesAbonnement(ServiceGestion.abonnement(), ServiceGestion.plans()),
                d -> ecranAbonnement(d.abonnement(), d.plans()));
    }

    private Parent ecranAbonnement(AbonnementDto a, List<PlanDto> plans) {
        VBox actuel = Ui.carte(Composants.titreSection("Votre plan : " + a.plan()), Composants.lignesInfos(200, new Object[][] {
                {"Statut", Ui.badge(a.statut())},
                {"Biens publiés", a.biensPublies() + (a.biensMax() == null ? " (sans limite)" : " sur " + a.biensMax())},
                {"Prix", a.prixMensuelFcfa() == null || a.prixMensuelFcfa().signum() == 0 ? "Gratuit" : Ui.m(a.prixMensuelFcfa()) + " / mois"},
                {"Valable jusqu’au", a.fin() == null ? "—" : Ui.date(a.fin())}}));
        ToggleGroup choixPlan = new ToggleGroup();
        HBox tuiles = new HBox(12);
        for (PlanDto p : plans) {
            ToggleButton t = Composants.tuile(p.nom(), (p.prixMensuelFcfa().signum() == 0 ? "Gratuit" : Ui.m(p.prixMensuelFcfa()) + " / mois") + " · "
                    + (p.biensMax() == null ? "biens illimités" : p.biensMax() + " bien(s)"), "star", choixPlan);
            t.setUserData(p);
            t.setPrefWidth(250);
            if (p.id() == a.planId()) t.setSelected(true);
            tuiles.getChildren().add(t);
        }
        ToggleGroup op = new ToggleGroup();
        HBox operateurs = tuilesOperateurs(op, Operateur.ORANGE_MONEY);
        TextField numero = Ui.saisie("07 00 00 00 00");
        if (Session.profil() != null) numero.setText(Session.profil().telephone());
        Label erreur = Ui.ligneErreur();
        Button souscrire = Composants.bouton("Souscrire", TypeBouton.PRINCIPAL, "star");
        souscrire.setOnAction(e -> {
            if (choixPlan.getSelectedToggle() == null) { Ui.montrer(erreur, "Choisissez un plan."); return; }
            PlanDto p = (PlanDto) choixPlan.getSelectedToggle().getUserData();
            boolean payant = p.prixMensuelFcfa().signum() > 0;
            if (payant && !Formats.telephoneValide(numero.getText())) { Ui.montrer(erreur, "Le numéro doit avoir 10 chiffres."); return; }
            Operateur o = op.getSelectedToggle() == null ? null : (Operateur) op.getSelectedToggle().getUserData();
            FenetreConfirmation f = new FenetreConfirmation("Passer au plan " + p.nom() + " ?")
                    .ajouterLigne("Prix", payant ? Ui.m(p.prixMensuelFcfa()) + " pour " + p.dureeMois() + " mois" : "Gratuit")
                    .ajouterLigne("Biens", p.biensMax() == null ? "Sans limite" : p.biensMax() + " au plus");
            if (payant) f.ajouterLigne("Paiement", Ui.libelle(o) + " · " + Formats.telephone(numero.getText()))
                    .avertissement("Paiement simulé : aucun argent réel n’est débité.");
            f.boutonConfirmer(payant ? "Payer et souscrire" : "Choisir ce plan", "check");
            f.surConfirmer(() -> Ui.agir(souscrire, erreur, () -> ServiceGestion.souscrire(new SouscriptionDemande(p.id(), o, numero.getText().replaceAll("\\D", ""))),
                    r -> abonnement()));
            c.confirmer(f);
        });
        VBox choix = Ui.carte(Composants.titreSection("Changer de plan"), tuiles, Composants.titreSection("Payer avec"), operateurs,
                Composants.champ("Numéro Mobile Money", numero, "phone", null), erreur, souscrire);
        return new VBox(24, Ui.retour("Mon profil", () -> c.communs.profil()), Composants.titre("Abonnement", "Le plan fixe le nombre de biens que vous pouvez publier."),
                new HBox(28, Ui.colonne(420, actuel), Ui.colonne(780, choix)));
    }
}
