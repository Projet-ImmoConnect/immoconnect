package ci.immoconnect.client.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.scene.Group;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

public final class Icones {
    private static final Map<String, String> P = new LinkedHashMap<>();
    static {
        P.put("home", "M 3 10.5 12 3 l 9 7.5 V 20 a 1 1 0 0 1 -1 1 h -5 v -6 H 9 v 6 H 4 a 1 1 0 0 1 -1 -1 z");
        P.put("building", "M 6.5 3 H 17.5 A 1.5 1.5 0 0 1 19 4.5 V 19.5 A 1.5 1.5 0 0 1 17.5 21 H 6.5 A 1.5 1.5 0 0 1 5 19.5 V 4.5 A 1.5 1.5 0 0 1 6.5 3 Z M 9 7 h 2 M 13 7 h 2 M 9 11 h 2 M 13 11 h 2 M 10 21 v -4 h 4 v 4");
        P.put("apt", "M 5.5 3 H 18.5 A 1.5 1.5 0 0 1 20 4.5 V 19.5 A 1.5 1.5 0 0 1 18.5 21 H 5.5 A 1.5 1.5 0 0 1 4 19.5 V 4.5 A 1.5 1.5 0 0 1 5.5 3 Z M 4 12 h 16 M 12 3 v 18");
        P.put("studio", "M 5 5 H 19 A 2 2 0 0 1 21 7 V 17 A 2 2 0 0 1 19 19 H 5 A 2 2 0 0 1 3 17 V 7 A 2 2 0 0 1 5 5 Z M 3 11 h 18 M 8 11 v 8");
        P.put("bed", "M 3 18 V 6 M 3 14 h 18 v 4 M 21 14 v -2 a 3 3 0 0 0 -3 -3 h -7 v 5 M 5.5 10.5 A 1.5 1.5 0 1 0 8.5 10.5 A 1.5 1.5 0 1 0 5.5 10.5 Z");
        P.put("store", "M 4 9 l 1.5 -5 h 13 L 20 9 v 11 H 4 z M 4 9 a 2.7 2.7 0 0 0 5.3 0 2.7 2.7 0 0 0 5.4 0 A 2.7 2.7 0 0 0 20 9 M 10 20 v -5 h 4 v 5");
        P.put("banknote", "M 4 6 H 20 A 2 2 0 0 1 22 8 V 16 A 2 2 0 0 1 20 18 H 4 A 2 2 0 0 1 2 16 V 8 A 2 2 0 0 1 4 6 Z M 9.5 12 A 2.5 2.5 0 1 0 14.5 12 A 2.5 2.5 0 1 0 9.5 12 Z M 6 10 v 4 M 18 10 v 4");
        P.put("message", "M 21 15 a 2 2 0 0 1 -2 2 H 8 l -5 4 V 5 a 2 2 0 0 1 2 -2 h 14 a 2 2 0 0 1 2 2 z");
        P.put("user", "M 8 8 A 4 4 0 1 0 16 8 A 4 4 0 1 0 8 8 Z M 4 21 a 8 8 0 0 1 16 0");
        P.put("users", "M 5.5 8 A 3.5 3.5 0 1 0 12.5 8 A 3.5 3.5 0 1 0 5.5 8 Z M 2.5 20 a 6.5 6.5 0 0 1 13 0 M 16 4.7 a 3.5 3.5 0 0 1 0 6.6 M 18.5 14.2 a 6.5 6.5 0 0 1 3 5.8");
        P.put("dashboard", "M 4.5 3 H 9.5 A 1.5 1.5 0 0 1 11 4.5 V 10.5 A 1.5 1.5 0 0 1 9.5 12 H 4.5 A 1.5 1.5 0 0 1 3 10.5 V 4.5 A 1.5 1.5 0 0 1 4.5 3 Z M 14.5 3 H 19.5 A 1.5 1.5 0 0 1 21 4.5 V 6.5 A 1.5 1.5 0 0 1 19.5 8 H 14.5 A 1.5 1.5 0 0 1 13 6.5 V 4.5 A 1.5 1.5 0 0 1 14.5 3 Z M 14.5 10 H 19.5 A 1.5 1.5 0 0 1 21 11.5 V 19.5 A 1.5 1.5 0 0 1 19.5 21 H 14.5 A 1.5 1.5 0 0 1 13 19.5 V 11.5 A 1.5 1.5 0 0 1 14.5 10 Z M 4.5 14 H 9.5 A 1.5 1.5 0 0 1 11 15.5 V 19.5 A 1.5 1.5 0 0 1 9.5 21 H 4.5 A 1.5 1.5 0 0 1 3 19.5 V 15.5 A 1.5 1.5 0 0 1 4.5 14 Z");
        P.put("filecheck", "M 14 3 H 7 a 2 2 0 0 0 -2 2 v 14 a 2 2 0 0 0 2 2 h 10 a 2 2 0 0 0 2 -2 V 8 z M 14 3 v 5 h 5 M 9 14.5 l 2 2 4 -4");
        P.put("file", "M 14 3 H 7 a 2 2 0 0 0 -2 2 v 14 a 2 2 0 0 0 2 2 h 10 a 2 2 0 0 0 2 -2 V 8 z M 14 3 v 5 h 5 M 9 13 h 6 M 9 17 h 6");
        P.put("list", "M 8 6 h 13 M 8 12 h 13 M 8 18 h 13 M 3.5 6 h 0.01 M 3.5 12 h 0.01 M 3.5 18 h 0.01");
        P.put("dots", "M 3.7 12 A 1.3 1.3 0 1 0 6.3 12 A 1.3 1.3 0 1 0 3.7 12 Z M 10.7 12 A 1.3 1.3 0 1 0 13.3 12 A 1.3 1.3 0 1 0 10.7 12 Z M 17.7 12 A 1.3 1.3 0 1 0 20.3 12 A 1.3 1.3 0 1 0 17.7 12 Z");
        P.put("bell", "M 6 9 a 6 6 0 0 1 12 0 c 0 6 2.5 7.5 2.5 7.5 h -17 S 6 15 6 9 z M 10 20 a 2 2 0 0 0 4 0");
        P.put("plus", "M 12 5 v 14 M 5 12 h 14");
        P.put("check", "m 5 12.5 4.5 4.5 L 19 7.5");
        P.put("chev", "m 9 6 6 6 -6 6");
        P.put("chevd", "m 6 9 6 6 6 -6");
        P.put("search", "M 4 11 A 7 7 0 1 0 18 11 A 7 7 0 1 0 4 11 Z M 20 20 l -4 -4");
        P.put("download", "M 12 4 v 11 M 8 11 l 4 4 4 -4 M 5 20 h 14");
        P.put("upload", "M 12 16 V 4 M 8 8 l 4 -4 4 4 M 5 20 h 14");
        P.put("share", "M 3.5 12 A 2.5 2.5 0 1 0 8.5 12 A 2.5 2.5 0 1 0 3.5 12 Z M 15.5 6 A 2.5 2.5 0 1 0 20.5 6 A 2.5 2.5 0 1 0 15.5 6 Z M 15.5 18 A 2.5 2.5 0 1 0 20.5 18 A 2.5 2.5 0 1 0 15.5 18 Z M 8.2 10.8 l 7.6 -3.6 M 8.2 13.2 l 7.6 3.6");
        P.put("copy", "M 10 8 H 18 A 2 2 0 0 1 20 10 V 18 A 2 2 0 0 1 18 20 H 10 A 2 2 0 0 1 8 18 V 10 A 2 2 0 0 1 10 8 Z M 16 8 V 6 a 2 2 0 0 0 -2 -2 H 6 a 2 2 0 0 0 -2 2 v 8 a 2 2 0 0 0 2 2 h 2");
        P.put("image", "M 5 4 H 19 A 2 2 0 0 1 21 6 V 18 A 2 2 0 0 1 19 20 H 5 A 2 2 0 0 1 3 18 V 6 A 2 2 0 0 1 5 4 Z M 7.2 10 A 1.8 1.8 0 1 0 10.8 10 A 1.8 1.8 0 1 0 7.2 10 Z M 21 16 l -5 -5 -8 8");
        P.put("camera", "M 4 8 h 3 l 2 -3 h 6 l 2 3 h 3 v 11 H 4 z M 8.5 13 A 3.5 3.5 0 1 0 15.5 13 A 3.5 3.5 0 1 0 8.5 13 Z");
        P.put("send", "m 3 11 18 -8 -8 18 -2 -8 z");
        P.put("phone", "M 9 2.5 H 15 A 2 2 0 0 1 17 4.5 V 19.5 A 2 2 0 0 1 15 21.5 H 9 A 2 2 0 0 1 7 19.5 V 4.5 A 2 2 0 0 1 9 2.5 Z M 11 18.5 h 2");
        P.put("mail", "M 5 5 H 19 A 2 2 0 0 1 21 7 V 17 A 2 2 0 0 1 19 19 H 5 A 2 2 0 0 1 3 17 V 7 A 2 2 0 0 1 5 5 Z M 3 7 l 9 6 9 -6");
        P.put("lock", "M 7 11 H 17 A 2 2 0 0 1 19 13 V 19 A 2 2 0 0 1 17 21 H 7 A 2 2 0 0 1 5 19 V 13 A 2 2 0 0 1 7 11 Z M 8 11 V 8 a 4 4 0 0 1 8 0 v 3");
        P.put("eye", "M 2 12 s 4 -7 10 -7 10 7 10 7 -4 7 -10 7 S 2 12 2 12 z M 9 12 A 3 3 0 1 0 15 12 A 3 3 0 1 0 9 12 Z");
        P.put("pin", "M 12 21 s 7 -6.2 7 -11.5 a 7 7 0 0 0 -14 0 C 5 14.8 12 21 12 21 z M 9.5 9.5 A 2.5 2.5 0 1 0 14.5 9.5 A 2.5 2.5 0 1 0 9.5 9.5 Z");
        P.put("calendar", "M 5 5 H 19 A 2 2 0 0 1 21 7 V 19 A 2 2 0 0 1 19 21 H 5 A 2 2 0 0 1 3 19 V 7 A 2 2 0 0 1 5 5 Z M 3 10 h 18 M 8 3 v 4 M 16 3 v 4");
        P.put("settings", "M 9 12 A 3 3 0 1 0 15 12 A 3 3 0 1 0 9 12 Z M 12 2 v 3 M 12 19 v 3 M 2 12 h 3 M 19 12 h 3 M 4.9 4.9 l 2.1 2.1 M 17 17 l 2.1 2.1 M 4.9 19.1 7 17 M 17 7 l 2.1 -2.1");
        P.put("shield", "M 12 3 4 6 v 6 c 0 5 3.5 8 8 9 4.5 -1 8 -4 8 -9 V 6 z M 8.5 12 l 2.5 2.5 4.5 -5");
        P.put("info", "M 3 12 A 9 9 0 1 0 21 12 A 9 9 0 1 0 3 12 Z M 12 11 v 6 M 12 7.5 h 0.01");
        P.put("help", "M 3 12 A 9 9 0 1 0 21 12 A 9 9 0 1 0 3 12 Z M 9.5 9.5 a 2.5 2.5 0 1 1 3.5 2.3 c -0.7 0.4 -1 0.9 -1 1.7 M 12 17 h 0.01");
        P.put("logout", "M 9 4 H 5 a 1 1 0 0 0 -1 1 v 14 a 1 1 0 0 0 1 1 h 4 M 16 8 l 4 4 -4 4 M 20 12 H 9");
        P.put("trash", "M 4 7 h 16 M 9 7 V 4 h 6 v 3 M 6 7 l 1 13 h 10 l 1 -13");
        P.put("star", "m 12 3 2.7 5.6 6.1 0.9 -4.4 4.3 1 6.1 L 12 17 l -5.4 2.9 1 -6.1 L 3.2 9.5 l 6.1 -0.9 z");
        P.put("wallet", "M 5 6 H 19 A 2 2 0 0 1 21 8 V 18 A 2 2 0 0 1 19 20 H 5 A 2 2 0 0 1 3 18 V 8 A 2 2 0 0 1 5 6 Z M 3 10 h 18 M 15.3 15 A 1.2 1.2 0 1 0 17.7 15 A 1.2 1.2 0 1 0 15.3 15 Z");
        P.put("alert", "M 12 3 2 20 h 20 z M 12 10 v 5 M 12 17.5 h 0.01");
        P.put("clock", "M 3 12 A 9 9 0 1 0 21 12 A 9 9 0 1 0 3 12 Z M 12 7 v 5 l 3 2");
        P.put("key", "M 4 15 A 4 4 0 1 0 12 15 A 4 4 0 1 0 4 15 Z M 11 12 l 9 -9 M 16 7 l 3 3");
    }

    private Icones() { }

    public static StackPane creer(String nom, double taille) {
        String d = P.get(nom);
        if (d == null) throw new IllegalArgumentException("Icone inconnue : " + nom);
        SVGPath chemin = new SVGPath();
        chemin.setContent(d);
        chemin.setFill(Color.TRANSPARENT);
        chemin.setStrokeWidth(2);
        chemin.setStrokeLineCap(StrokeLineCap.ROUND);
        chemin.setStrokeLineJoin(StrokeLineJoin.ROUND);
        chemin.getStyleClass().add("icone");
        double echelle = taille / 24.0;
        chemin.setScaleX(echelle);
        chemin.setScaleY(echelle);
        Group groupe = new Group(chemin);
        StackPane boite = new StackPane(groupe);
        boite.setMinSize(taille, taille);
        boite.setPrefSize(taille, taille);
        boite.setMaxSize(taille, taille);
        boite.getStyleClass().add("boite-icone");
        return boite;
    }
}
