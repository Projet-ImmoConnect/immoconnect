package ci.immoconnect.client.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

public final class Composants {
    private Composants() { }

    public enum TypeBouton {
        PRINCIPAL("bouton-principal"), SECONDAIRE("bouton-secondaire"), PLEIN("bouton-plein"),
        DANGER("bouton-danger"), DANGER_CONTOUR("bouton-danger-contour");
        final String classe;
        TypeBouton(String classe) { this.classe = classe; }
    }

    public enum Statut {
        PAYE("badge-paye"), ATTENTE("badge-attente"), REFUS("badge-refus"), INFO("badge-info");
        final String classe;
        Statut(String classe) { this.classe = classe; }
    }

    public static Label titre(String texte) { return label(texte, "titre-ecran"); }

    public static VBox titre(String texte, String sousTitre) {
        VBox v = new VBox(4, titre(texte), texte(sousTitre));
        return v;
    }

    public static Label titreSection(String texte) { return label(texte, "titre-section"); }

    public static Label texte(String texte) {
        Label l = label(texte, "texte-secondaire");
        l.setWrapText(true);
        return l;
    }

    public static Label legende(String texte) { return label(texte, "legende"); }

    public static Hyperlink lien(String texte) {
        Hyperlink h = new Hyperlink(texte);
        h.getStyleClass().add("lien");
        return h;
    }

    public static Button bouton(String texte, TypeBouton type) { return bouton(texte, type, null); }

    public static Button bouton(String texte, TypeBouton type, String icone) {
        Button b = new Button(texte);
        b.getStyleClass().add(type.classe);
        if (icone != null) b.setGraphic(Icones.creer(icone, 20));
        return b;
    }

    public static Button boutonRond(String icone, String description) {
        Button b = new Button();
        b.getStyleClass().add("bouton-rond");
        b.setGraphic(Icones.creer(icone, 20));
        b.setAccessibleText(description);
        b.setTooltip(new Tooltip(description));
        return b;
    }

    public static VBox champ(String etiquette, TextInputControl saisie, String icone, String aide) {
        VBox v = new VBox();
        v.getStyleClass().add("champ");
        Label lab = label(etiquette, "etiquette");
        lab.setLabelFor(saisie);
        v.getChildren().add(lab);
        if (icone != null) {
            HBox boite = new HBox(Icones.creer(icone, 20), saisie);
            boite.getStyleClass().add("champ-avec-icone");
            HBox.setHgrow(saisie, Priority.ALWAYS);
            v.getChildren().add(boite);
        } else {
            v.getChildren().add(saisie);
        }
        Label bas = new Label(aide == null ? "" : aide);
        bas.getStyleClass().add("aide");
        bas.setWrapText(true);
        bas.setVisible(aide != null);
        bas.setManaged(aide != null);
        v.getChildren().add(bas);
        v.getProperties().put("aide", aide);
        return v;
    }

    public static void afficherErreur(VBox champ, String message) {
        Node saisie = champ.getChildren().get(1);
        if (!saisie.getStyleClass().contains("champ-erreur")) saisie.getStyleClass().add("champ-erreur");
        Label bas = (Label) champ.getChildren().get(2);
        bas.setText(message);
        bas.getStyleClass().setAll("label", "message-erreur");
        bas.setGraphic(Icones.creer("alert", 14));
        bas.setVisible(true);
        bas.setManaged(true);
    }

    public static void effacerErreur(VBox champ) {
        champ.getChildren().get(1).getStyleClass().remove("champ-erreur");
        Label bas = (Label) champ.getChildren().get(2);
        Object aide = champ.getProperties().get("aide");
        bas.getStyleClass().setAll("label", "aide");
        bas.setGraphic(null);
        bas.setText(aide == null ? "" : aide.toString());
        bas.setVisible(aide != null);
        bas.setManaged(aide != null);
    }

    public static Label badge(String texte, Statut statut) {
        Label l = label(texte, "badge");
        l.getStyleClass().add(statut.classe);
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    public static HBox bandeau(String texte, boolean attention) {
        Label l = new Label(texte);
        l.setWrapText(true);
        HBox h = new HBox(Icones.creer("info", 22), l);
        h.getStyleClass().add(attention ? "bandeau-attention" : "bandeau-info");
        return h;
    }

    public static VBox carte(String titre, String... lignes) {
        VBox v = new VBox();
        v.getStyleClass().add("carte");
        v.getChildren().add(label(titre, "carte-titre"));
        for (String l : lignes) {
            Label x = label(l, "carte-ligne");
            x.setWrapText(true);
            v.getChildren().add(x);
        }
        return v;
    }

    public static VBox statistique(String libelle, String valeur, String icone, String sousTexte, String variante) {
        Label lib = label(libelle, "stat-libelle");
        StackPane pastille = new StackPane(Icones.creer(icone, 20));
        pastille.getStyleClass().add("pastille-carre");
        if (variante != null) pastille.getStyleClass().add(variante);
        HBox haut = new HBox(lib, espaceur(), pastille);
        haut.setAlignment(Pos.TOP_LEFT);
        Label val = label(valeur, "stat-valeur");
        if ("refus".equals(variante)) val.getStyleClass().add("refus");
        VBox v = new VBox(2, haut, val);
        if (sousTexte != null) v.getChildren().add(label(sousTexte, "stat-sous"));
        v.getStyleClass().add("carte");
        return v;
    }

    public static VBox lignesInfos(double largeurCle, Object[][] lignes) {
        VBox v = new VBox();
        for (int i = 0; i < lignes.length; i++) {
            Label cle = label(String.valueOf(lignes[i][0]), "info-cle");
            cle.setMinWidth(largeurCle);
            cle.setPrefWidth(largeurCle);
            Node valeur = lignes[i][1] instanceof Node n ? n : label(String.valueOf(lignes[i][1]), "info-valeur");
            HBox h = new HBox(cle, valeur);
            h.getStyleClass().add("ligne-info");
            if (i == lignes.length - 1) h.getStyleClass().add("derniere");
            v.getChildren().add(h);
        }
        return v;
    }

    public static HBox ligneListe(String icone, String titre, String sousTexte, Node droite) {
        StackPane pastille = new StackPane(Icones.creer(icone, 20));
        pastille.getStyleClass().add("pastille-ronde");
        VBox textes = new VBox(2, label(titre, "ligne-titre"));
        if (sousTexte != null && !sousTexte.isEmpty()) textes.getChildren().add(label(sousTexte, "ligne-sous"));
        textes.setAlignment(Pos.CENTER_LEFT);
        textes.setMinWidth(0);
        HBox.setHgrow(textes, Priority.SOMETIMES);
        HBox h = new HBox(pastille, textes, espaceur());
        if (droite != null) {
            if (droite instanceof Region r) r.setMinWidth(Region.USE_PREF_SIZE);
            h.getChildren().add(droite);
        }
        h.getStyleClass().add("ligne-liste");
        return h;
    }

    public static VBox liste(HBox... lignes) {
        VBox v = new VBox(lignes);
        v.getStyleClass().add("liste");
        if (lignes.length > 0) lignes[lignes.length - 1].getStyleClass().add("derniere");
        return v;
    }

    public static Circle pointNonLu() {
        Circle c = new Circle(6);
        c.getStyleClass().add("point-non-lu");
        return c;
    }

    public static HBox barreTitre(String titre, Button action) {
        HBox h = new HBox(titre(titre), espaceur());
        if (action != null) h.getChildren().add(action);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    public static HBox piedEcran(Button gauche, Button droite) {
        HBox h = new HBox(gauche, espaceur(), droite);
        h.getStyleClass().add("barre-actions");
        return h;
    }

    public static Region espaceur() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    public static HBox barreOnglets(ToggleGroup groupe, String... noms) {
        HBox h = new HBox();
        h.getStyleClass().add("barre-onglets");
        for (String n : noms) {
            ToggleButton t = new ToggleButton(n);
            t.getStyleClass().add("onglet");
            t.setToggleGroup(groupe);
            t.setUserData(n);
            h.getChildren().add(t);
        }
        if (!groupe.getToggles().isEmpty()) groupe.getToggles().get(0).setSelected(true);
        groupeObligatoire(groupe);
        return h;
    }

    public static void groupeObligatoire(ToggleGroup groupe) {
        groupe.selectedToggleProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau == null && ancien != null) ancien.setSelected(true);
        });
    }

    public static ToggleButton tuile(String titre, String sousTitre, String icone, ToggleGroup groupe) {
        StackPane pastille = new StackPane(Icones.creer(icone, 24));
        pastille.getStyleClass().add("pastille-ronde");
        pastille.setMinSize(44, 44);
        pastille.setPrefSize(44, 44);
        pastille.setMaxSize(44, 44);
        VBox contenu = new VBox(6, pastille, label(titre, "ligne-titre"));
        if (sousTitre != null) contenu.getChildren().add(label(sousTitre, "tuile-sous"));
        contenu.setAlignment(Pos.TOP_LEFT);
        ToggleButton t = new ToggleButton();
        t.setGraphic(contenu);
        t.getStyleClass().add("tuile");
        t.setToggleGroup(groupe);
        t.setUserData(titre);
        t.setAccessibleText(titre);
        return t;
    }

    public static HBox etapes(int enCours, String... noms) {
        HBox h = new HBox();
        h.setAlignment(Pos.TOP_CENTER);
        for (int i = 0; i < noms.length; i++) {
            Label rond = new Label(i < enCours ? "" : String.valueOf(i + 1));
            rond.getStyleClass().add("etape-rond");
            String etat = i < enCours ? "fait" : (i == enCours ? "en-cours" : "a-faire");
            rond.getStyleClass().add(etat);
            if (i < enCours) rond.setGraphic(Icones.creer("check", 16));
            Label lib = label(noms[i], "etape-libelle");
            if (i == enCours) lib.getStyleClass().add("en-cours");
            VBox etape = new VBox(rond, lib);
            etape.getStyleClass().add("etape");
            etape.setMinWidth(110);
            h.getChildren().add(etape);
            if (i < noms.length - 1) {
                Region trait = new Region();
                trait.getStyleClass().add("etape-trait");
                if (i < enCours) trait.getStyleClass().add("fait");
                VBox porteur = new VBox(trait);
                porteur.setPadding(new Insets(14, 0, 0, 0));
                HBox.setHgrow(porteur, Priority.ALWAYS);
                h.getChildren().add(porteur);
            }
        }
        return h;
    }

    public static StackPane zoneImage(double largeur, double hauteur, String icone, String legende) {
        VBox v = new VBox(6, Icones.creer(icone, 44));
        v.setAlignment(Pos.CENTER);
        if (legende != null) {
            Label l = label(legende, "etiquette");
            l.setStyle("-fx-text-fill: -ic-ocean;");
            v.getChildren().add(l);
        }
        StackPane s = new StackPane(v);
        s.getStyleClass().add("zone-image");
        s.setPrefSize(largeur, hauteur);
        s.setMinSize(largeur, hauteur);
        return s;
    }

    public static VBox blocCode(String code, String ligneLogement, String ligneValidite) {
        VBox v = new VBox(label("Code d'invitation", "legende"), label(code, "code-valeur"));
        if (ligneLogement != null) v.getChildren().add(label(ligneLogement, "info-valeur"));
        if (ligneValidite != null) v.getChildren().add(label(ligneValidite, "aide"));
        v.getStyleClass().add("bloc-code");
        return v;
    }

    public static VBox chronologie(String[][] jalons) {
        VBox v = new VBox();
        for (String[] j : jalons) {
            Circle rond = new Circle(13);
            rond.getStyleClass().addAll("jalon-rond", j[2]);
            StackPane pastille = new StackPane(rond);
            if ("fait".equals(j[2])) pastille.getChildren().add(Icones.creer("check", 14));
            pastille.getStyleClass().add("icone-nuit");
            VBox textes = new VBox(2, label(j[0], "jalon-titre"));
            if ("a-faire".equals(j[2])) textes.getChildren().get(0).getStyleClass().add("a-faire");
            if (j[1] != null && !j[1].isEmpty()) textes.getChildren().add(label(j[1], "ligne-sous"));
            HBox h = new HBox(pastille, textes);
            h.getStyleClass().add("jalon");
            v.getChildren().add(h);
        }
        return v;
    }

    public static HBox bulle(String texte, String heure, boolean moi) {
        Label t = new Label(texte);
        t.setWrapText(true);
        Label h = label(heure, "bulle-heure");
        VBox b = new VBox(4, t, h);
        b.getStyleClass().add(moi ? "bulle-moi" : "bulle-autre");
        if (moi) b.setAlignment(Pos.TOP_RIGHT);
        HBox ligne = moi ? new HBox(espaceur(), b) : new HBox(b, espaceur());
        return ligne;
    }

    private static Label label(String texte, String classe) {
        Label l = new Label(texte);
        l.getStyleClass().add(classe);
        return l;
    }

    public static VBox etatVide(String icone, String titre, String texte, Button action) {
        Circle disque = new Circle(44);
        disque.getStyleClass().add("etat-vide-disque");
        StackPane pastille = new StackPane(disque, Icones.creer(icone, 40));
        pastille.getStyleClass().add("icone-accent");
        Label t = label(titre, "titre-section");
        Label p = label(texte, "texte-secondaire");
        p.setWrapText(true);
        p.setMaxWidth(520);
        p.setAlignment(Pos.CENTER);
        VBox v = new VBox(14, pastille, t, p);
        if (action != null) v.getChildren().add(action);
        v.getStyleClass().addAll("carte", "etat-vide");
        v.setAlignment(Pos.CENTER);
        return v;
    }
}
