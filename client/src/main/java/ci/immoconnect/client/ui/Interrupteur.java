package ci.immoconnect.client.ui;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.scene.Cursor;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class Interrupteur extends StackPane {
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
    private final BooleanProperty selectionne = new SimpleBooleanProperty(false);
    private final Circle glissant = new Circle(10);

    public Interrupteur(boolean valeur, String description) {
        getStyleClass().add("interrupteur");
        Rectangle piste = new Rectangle(48, 26);
        piste.setArcWidth(26);
        piste.setArcHeight(26);
        piste.getStyleClass().add("piste");
        glissant.getStyleClass().add("bouton-glissant");
        getChildren().addAll(piste, glissant);
        setMinSize(48, 26);
        setPrefSize(48, 26);
        setMaxSize(48, 26);
        setCursor(Cursor.HAND);
        setFocusTraversable(true);
        setAccessibleText(description);

        selectionne.addListener((obs, ancien, nouveau) -> mettreAJour(nouveau));
        setOnMouseClicked(e -> basculer());
        setOnKeyPressed(e -> { if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) basculer(); });
        selectionne.set(valeur);
        mettreAJour(valeur);
    }

    private void basculer() { selectionne.set(!selectionne.get()); }

    private void mettreAJour(boolean oui) {
        pseudoClassStateChanged(SELECTED, oui);
        glissant.setTranslateX(oui ? 11 : -11);
    }

    public BooleanProperty selectionneProperty() { return selectionne; }
    public boolean isSelectionne() { return selectionne.get(); }
}
