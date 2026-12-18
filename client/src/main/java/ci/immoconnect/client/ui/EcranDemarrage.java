package ci.immoconnect.client.ui;

import ci.immoconnect.client.services.Config;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class EcranDemarrage extends StackPane {
    private final ProgressBar progression = new ProgressBar(-1);
    private final Label message = new Label("Chargement en cours…");
    private final Button reessayer = Composants.bouton("Réessayer", Composants.TypeBouton.PRINCIPAL);
    private final Hyperlink changerAdresse = new Hyperlink("Changer l’adresse du serveur");
    private final TextField champAdresse = new TextField();
    private final Button enregistrer = Composants.bouton("Enregistrer et réessayer", Composants.TypeBouton.PRINCIPAL);
    private final Label adresseActuelle = new Label();
    private final VBox zoneAdresse;

    public EcranDemarrage() {
        getStyleClass().add("ecran-demarrage");
        ImageView logo = new ImageView(Theme.image("logo-horizontal-fond-sombre.png"));
        logo.setFitWidth(420);
        logo.setPreserveRatio(true);
        progression.getStyleClass().add("progression-demarrage");
        progression.setPrefWidth(320);
        message.getStyleClass().add("message-demarrage");
        message.setWrapText(true);
        message.setMaxWidth(560);
        changerAdresse.getStyleClass().add("lien-demarrage");
        champAdresse.setPromptText("http://localhost:8080");
        champAdresse.setPrefWidth(420);
        adresseActuelle.getStyleClass().add("message-demarrage");
        HBox ligne = new HBox(12, champAdresse, enregistrer);
        ligne.setAlignment(Pos.CENTER);
        zoneAdresse = new VBox(10, adresseActuelle, ligne);
        zoneAdresse.setAlignment(Pos.CENTER);
        montrer(reessayer, false);
        montrer(changerAdresse, false);
        montrer(zoneAdresse, false);
        VBox centre = new VBox(28, logo, progression, message, reessayer, changerAdresse, zoneAdresse);
        centre.setAlignment(Pos.CENTER);
        getChildren().add(centre);
    }

    public void avancer(double valeur) { progression.setProgress(valeur); }

    public void echec(String texte, Runnable surReessayer) {
        message.setText(texte);
        if (!message.getStyleClass().contains("erreur")) message.getStyleClass().add("erreur");
        montrer(reessayer, true);
        montrer(changerAdresse, true);
        Runnable relancer = () -> {
            message.getStyleClass().remove("erreur");
            message.setText("Chargement en cours…");
            montrer(reessayer, false);
            montrer(changerAdresse, false);
            montrer(zoneAdresse, false);
            surReessayer.run();
        };
        reessayer.setOnAction(e -> relancer.run());
        changerAdresse.setOnAction(e -> {
            adresseActuelle.setText("Adresse actuelle : " + Config.adresseBackend());
            champAdresse.setText("");
            montrer(changerAdresse, false);
            montrer(zoneAdresse, true);
            champAdresse.requestFocus();
        });
        enregistrer.setOnAction(e -> {
            try {
                Config.enregistrer(champAdresse.getText());
                relancer.run();
            } catch (IllegalArgumentException ex) {
                adresseActuelle.setText(ex.getMessage());
            }
        });
        champAdresse.setOnAction(e -> enregistrer.fire());
    }

    private static void montrer(Node n, boolean visible) {
        n.setVisible(visible);
        n.setManaged(visible);
    }
}
