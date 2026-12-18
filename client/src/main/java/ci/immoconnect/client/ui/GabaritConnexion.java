package ci.immoconnect.client.ui;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

public class GabaritConnexion extends StackPane {
    private final StackPane zoneFormulaire = new StackPane();

    public GabaritConnexion(Node formulaire) {
        this(formulaire, new String[] {"Gérez vos logements", "et vos loyers en toute", "confiance."},
                new String[][] {{"building", "Publiez vos biens et invitez vos locataires"},
                                {"banknote", "Suivez les loyers, reçus et quittances"},
                                {"shield", "Pièces examinées par IMMOConnect"}});
    }

    public GabaritConnexion(Node formulaire, String[] accroche, String[][] arguments) {
        ImageView logo = new ImageView(Theme.image("logo-horizontal-fond-sombre.png"));
        logo.setFitWidth(338);
        logo.setPreserveRatio(true);
        VBox contenu = new VBox(logo);
        contenu.getStyleClass().add("panneau-marque-contenu");
        VBox textes = new VBox(2);
        for (int i = 0; i < accroche.length; i++) {
            Label l = new Label(accroche[i]);
            l.getStyleClass().add(i == 2 ? "accroche-accent" : "accroche");
            textes.getChildren().add(l);
        }
        contenu.getChildren().add(textes);
        VBox args = new VBox(18);
        for (String[] a : arguments) {
            Label l = new Label(a[1], Icones.creer(a[0], 22));
            l.getStyleClass().add("argument");
            args.getChildren().add(l);
        }
        contenu.getChildren().add(args);

        SVGPath vague1 = new SVGPath();
        vague1.setContent("M0 50 C140 0 300 90 520 30 V250 H0 Z");
        vague1.getStyleClass().add("vague-1");
        SVGPath vague2 = new SVGPath();
        vague2.setContent("M0 130 C160 90 320 180 520 120 V250 H0 Z");
        vague2.getStyleClass().add("vague-2");
        Group vagues = new Group(vague1, vague2);

        StackPane panneau = new StackPane(vagues, contenu);
        StackPane.setAlignment(vagues, Pos.BOTTOM_LEFT);
        StackPane.setAlignment(contenu, Pos.TOP_LEFT);
        panneau.getStyleClass().add("panneau-marque");

        Label mention = new Label("Version de démonstration : codes et paiements simulés");
        mention.getStyleClass().add("mention-demo");
        zoneFormulaire.getChildren().addAll(formulaire, mention);
        StackPane.setAlignment(mention, Pos.BOTTOM_CENTER);
        mention.setTranslateY(-20);
        zoneFormulaire.getStyleClass().add("zone-formulaire");

        HBox ligne = new HBox(panneau, zoneFormulaire);
        HBox.setHgrow(zoneFormulaire, Priority.ALWAYS);
        getChildren().add(ligne);
    }

    public void confirmer(FenetreConfirmation fenetre) { fenetre.afficherDans(this); }
}
