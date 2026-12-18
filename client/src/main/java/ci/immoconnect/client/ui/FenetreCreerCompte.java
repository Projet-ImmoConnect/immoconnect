package ci.immoconnect.client.ui;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class FenetreCreerCompte extends StackPane {
    public static final double LARGEUR = 600;
    private final Button continuer = Composants.bouton("Continuer la visite", Composants.TypeBouton.SECONDAIRE);
    private final Button connexion = Composants.bouton("Me connecter", Composants.TypeBouton.PLEIN);
    private final Button creer = Composants.bouton("Créer un compte", Composants.TypeBouton.PRINCIPAL);

    public FenetreCreerCompte(String titre) {
        getStyleClass().add("voile");
        VBox carte = new VBox();
        carte.getStyleClass().add("fenetre-confirmation");
        carte.setPrefWidth(LARGEUR);
        carte.setMaxWidth(LARGEUR);
        carte.setMaxHeight(Region.USE_PREF_SIZE);
        var texte = Composants.texte("En visite, vous pouvez tout regarder et tout essayer, mais rien n’est enregistré. "
                + "Créez un compte gratuit ou connectez-vous pour agir pour de vrai.");
        texte.setMaxWidth(540);
        continuer.setPrefWidth(186);
        connexion.setPrefWidth(150);
        creer.setPrefWidth(176);
        carte.getChildren().addAll(Composants.titreSection(titre), texte, new HBox(14, continuer, connexion, creer));
        getChildren().add(carte);
        continuer.setOnAction(e -> fermer());
        setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ESCAPE) fermer(); });
    }

    public FenetreCreerCompte surConnexion(Runnable a) { connexion.setOnAction(e -> { fermer(); a.run(); }); return this; }
    public FenetreCreerCompte surCreationCompte(Runnable a) { creer.setOnAction(e -> { fermer(); a.run(); }); return this; }

    public void afficherDans(StackPane hote) {
        hote.getChildren().add(this);
        Platform.runLater(continuer::requestFocus);
    }

    public void fermer() {
        if (getParent() instanceof StackPane p) p.getChildren().remove(this);
    }
}
