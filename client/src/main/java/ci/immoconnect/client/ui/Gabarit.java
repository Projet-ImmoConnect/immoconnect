package ci.immoconnect.client.ui;

import javafx.beans.binding.Bindings;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class Gabarit extends StackPane {
    private final BorderPane cadre = new BorderPane();
    private final ScrollPane defilement = new ScrollPane();
    private final BarreHaut barreHaut;
    private final BarreNavigation navigation;

    public Gabarit(Espace espace, String initiales) {
        getStyleClass().add(espace.classeCss());
        barreHaut = new BarreHaut(espace, initiales);
        navigation = new BarreNavigation(espace);
        defilement.getStyleClass().add("defilement");
        defilement.setFitToWidth(true);
        defilement.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        cadre.setTop(barreHaut);
        cadre.setCenter(defilement);
        cadre.setBottom(navigation);
        getChildren().add(cadre);
    }

    public void afficherEcran(Parent ecran) {
        if (!ecran.getStyleClass().contains("contenu")) ecran.getStyleClass().add("contenu");
        if (ecran instanceof Region r) {
            r.minHeightProperty().bind(Bindings.createDoubleBinding(
                    () -> defilement.getViewportBounds().getHeight(), defilement.viewportBoundsProperty()));
        }
        defilement.setContent(ecran);
        defilement.setVvalue(0);
    }

    public void afficherBandeauVisite(BandeauVisite bandeau) {
        cadre.setTop(new VBox(barreHaut, bandeau));
    }

    public void confirmer(FenetreConfirmation fenetre) { fenetre.afficherDans(this); }

    public BarreHaut getBarreHaut() { return barreHaut; }
    public BarreNavigation getNavigation() { return navigation; }
}
