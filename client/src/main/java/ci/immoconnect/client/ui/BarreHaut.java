package ci.immoconnect.client.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

public class BarreHaut extends VBox {
    private final Button aide = Composants.boutonRond("help", "Aide et service client");
    private final Button notifications = Composants.boutonRond("bell", "Notifications");
    private final Circle pointAlerte = new Circle(5);

    public BarreHaut(Espace espace, String initiales) {
        Region bande = new Region();
        bande.getStyleClass().add("bande-espace");

        ImageView logo = new ImageView(Theme.image("logo-horizontal.png"));
        logo.setFitHeight(36);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);

        Label pastille = new Label(espace.libelle());
        pastille.getStyleClass().add("pastille-espace");

        pointAlerte.getStyleClass().add("point-alerte");
        pointAlerte.setMouseTransparent(true);
        StackPane cloche = new StackPane(notifications, pointAlerte);
        StackPane.setAlignment(pointAlerte, Pos.TOP_RIGHT);
        StackPane.setMargin(pointAlerte, new Insets(4, 6, 0, 0));

        Label avatar = new Label(initiales);
        avatar.getStyleClass().add("avatar");

        HBox barre = new HBox(logo, Composants.espaceur(), pastille);
        if (espace != Espace.ADMINISTRATEUR) barre.getChildren().add(aide);
        barre.getChildren().addAll(cloche, avatar);
        barre.getStyleClass().add("barre-haut");

        getChildren().addAll(bande, barre);
    }

    public Button boutonAide() { return aide; }
    public Button boutonNotifications() { return notifications; }

    public void setNotificationsNonLues(boolean oui) { pointAlerte.setVisible(oui); }
}
