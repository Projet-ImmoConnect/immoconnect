package ci.immoconnect.client.ui;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;

public final class Theme {
    public static final String FEUILLE = "/css/immoconnect.css";
    private static boolean policesChargees;

    private Theme() { }

    public static void chargerPolices() {
        if (policesChargees) return;
        try (InputStream in = Theme.class.getResourceAsStream("/fonts/Montserrat-Bold.ttf")) {
            if (in != null) Font.loadFont(in, 12);
        } catch (IOException e) {
            System.err.println("Montserrat non chargée, Arial sera utilisée : " + e.getMessage());
        }
        policesChargees = true;
    }

    public static void appliquer(Scene scene) {
        chargerPolices();
        scene.getStylesheets().add(Objects.requireNonNull(Theme.class.getResource(FEUILLE), FEUILLE).toExternalForm());
    }

    public static Image image(String nom) {
        return new Image(Objects.requireNonNull(Theme.class.getResourceAsStream("/images/" + nom), nom));
    }
}
