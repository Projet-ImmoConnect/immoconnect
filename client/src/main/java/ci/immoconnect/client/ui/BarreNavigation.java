package ci.immoconnect.client.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class BarreNavigation extends HBox {
    private final ToggleGroup groupe = new ToggleGroup();
    private final Map<String, ToggleButton> boutons = new LinkedHashMap<>();
    private Consumer<String> surChoix = libelle -> { };

    public BarreNavigation(Espace espace) {
        getStyleClass().add("barre-navigation");
        for (Espace.EntreeNav entree : espace.navigation()) {
            StackPane pastille = new StackPane(Icones.creer(entree.icone(), 22));
            pastille.getStyleClass().add("pastille-icone");
            ToggleButton b = new ToggleButton(entree.libelle(), pastille);
            b.getStyleClass().add("onglet-nav");
            b.setToggleGroup(groupe);
            b.setOnAction(e -> {
                b.setSelected(true);
                surChoix.accept(entree.libelle());
            });
            boutons.put(entree.libelle(), b);
            getChildren().add(b);
        }
    }

    public void setActif(String libelle) {
        ToggleButton b = libelle == null ? null : boutons.get(libelle);
        if (b != null) b.setSelected(true);
        else if (groupe.getSelectedToggle() != null) groupe.getSelectedToggle().setSelected(false);
    }

    public void setSurChoix(Consumer<String> action) { this.surChoix = action; }
}
