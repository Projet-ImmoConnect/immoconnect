package ci.immoconnect.client.ui;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class FenetreConfirmation extends StackPane {
    public static final double LARGEUR = 600;
    private final VBox carte = new VBox();
    private final VBox lignes = new VBox();
    private final VBox zoneAvertissement = new VBox();
    private final Button modifier = Composants.bouton("Modifier", Composants.TypeBouton.SECONDAIRE);
    private final Button confirmer = Composants.bouton("Confirmer", Composants.TypeBouton.PRINCIPAL, "check");
    private Runnable surConfirmer = () -> { };
    private Runnable surModifier = () -> { };

    public FenetreConfirmation(String titre) {
        getStyleClass().add("voile");
        carte.getStyleClass().add("fenetre-confirmation");
        carte.setPrefWidth(LARGEUR);
        carte.setMaxWidth(LARGEUR);
        carte.setMaxHeight(Region.USE_PREF_SIZE);

        modifier.setPrefWidth(160);
        confirmer.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(confirmer, Priority.ALWAYS);
        HBox boutons = new HBox(14, modifier, confirmer);

        carte.getChildren().addAll(Composants.titreSection(titre), lignes, zoneAvertissement, boutons);
        getChildren().add(carte);

        modifier.setOnAction(e -> { fermer(); surModifier.run(); });
        confirmer.setOnAction(e -> { fermer(); surConfirmer.run(); });
        setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ESCAPE) { fermer(); surModifier.run(); } });
    }

    public FenetreConfirmation ajouterLigne(String cle, String valeur) {
        Object[][] l = {{cle, valeur}};
        VBox v = Composants.lignesInfos((LARGEUR - 40) * 0.42, l);
        lignes.getChildren().addAll(v.getChildren());
        for (int i = 0; i < lignes.getChildren().size(); i++) {
            lignes.getChildren().get(i).getStyleClass().remove("derniere");
        }
        if (!lignes.getChildren().isEmpty()) lignes.getChildren().get(lignes.getChildren().size() - 1).getStyleClass().add("derniere");
        return this;
    }

    public FenetreConfirmation avertissement(String texte) {
        zoneAvertissement.getChildren().setAll(Composants.bandeau(texte, true));
        return this;
    }

    public FenetreConfirmation boutonConfirmer(String texte, String icone) {
        confirmer.setText(texte);
        confirmer.setGraphic(icone == null ? null : Icones.creer(icone, 20));
        return this;
    }

    public FenetreConfirmation surConfirmer(Runnable action) { this.surConfirmer = action; return this; }
    public FenetreConfirmation surModifier(Runnable action) { this.surModifier = action; return this; }

    public void afficherDans(StackPane hote) {
        hote.getChildren().add(this);
        Platform.runLater(modifier::requestFocus);
    }

    public void fermer() {
        if (getParent() instanceof StackPane p) p.getChildren().remove(this);
    }
}
