package ci.immoconnect.client.ui;

import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

public class EcransPresentation extends StackPane {
    public record Point(String icone, String titre, String texte) { }
    public record Page(String icone, String surTitre, String titre1, String titre2, String texte, List<Point> points, String bouton) { }

    public static final List<Page> PAGES = List.of(
        new Page("home", "Bienvenue", "La location,", "en toute confiance",
            "IMMOConnect réunit propriétaires et locataires de Côte d’Ivoire dans une seule application : biens, contrats, loyers et reçus.",
            List.of(new Point("building", "Tout au même endroit", "Biens, logements, contrats et messages"),
                    new Point("banknote", "Des loyers suivis", "Échéances, paiements et reçus automatiques"),
                    new Point("help", "Une équipe à votre écoute", "Service client dans l’application")), "Suivant"),
        new Page("building", "Vous êtes propriétaire", "Gérez vos biens", "sans papier",
            "Immeubles, cités, villas, magasins : publiez vos biens et suivez chaque logement en un coup d’œil.",
            List.of(new Point("plus", "Publiez en quelques étapes", "Un assistant vous guide, logement par logement"),
                    new Point("key", "Invitez vos locataires", "Un code par logement, à envoyer par WhatsApp"),
                    new Point("banknote", "Suivez vos loyers", "Payés, en attente, en retard : tout est clair")), "Suivant"),
        new Page("key", "Vous êtes locataire", "Votre logement,", "votre loyer, vos reçus",
            "Rejoignez votre logement avec le code de votre propriétaire, payez par mobile money et gardez toutes vos quittances.",
            List.of(new Point("key", "Rejoignez votre logement", "Avec le code reçu de votre propriétaire"),
                    new Point("phone", "Payez votre loyer", "Orange Money, MTN, Moov ou Wave"),
                    new Point("file", "Gardez vos reçus", "Téléchargez et partagez vos quittances")), "Commencer"));

    private final StackPane illustration = new StackPane();
    private final VBox droite = new VBox(16);
    private Runnable surTerminer = () -> { };
    private int index = 0;

    public EcransPresentation() {
        ImageView logo = new ImageView(Theme.image("logo-horizontal-fond-sombre.png"));
        logo.setFitWidth(220);
        logo.setPreserveRatio(true);
        SVGPath v1 = new SVGPath(); v1.setContent("M0 50 C140 0 300 90 520 30 V250 H0 Z"); v1.getStyleClass().add("vague-1");
        SVGPath v2 = new SVGPath(); v2.setContent("M0 130 C160 90 320 180 520 120 V250 H0 Z"); v2.getStyleClass().add("vague-2");
        Group vagues = new Group(v1, v2);
        StackPane gauche = new StackPane(vagues, illustration, logo);
        StackPane.setAlignment(vagues, Pos.BOTTOM_LEFT);
        StackPane.setAlignment(logo, Pos.TOP_LEFT);
        logo.setTranslateX(56); logo.setTranslateY(48);
        gauche.getStyleClass().add("panneau-marque");
        droite.getStyleClass().add("presentation-droite");
        HBox ligne = new HBox(gauche, droite);
        HBox.setHgrow(droite, Priority.ALWAYS);
        getChildren().add(ligne);
        afficher(0);
    }

    public EcransPresentation surTerminer(Runnable action) { this.surTerminer = action; return this; }

    public void afficher(int n) {
        index = n;
        Page p = PAGES.get(n);
        Circle halo = new Circle(110); halo.getStyleClass().add("presentation-halo");
        Circle disque = new Circle(80); disque.getStyleClass().add("presentation-disque");
        StackPane icone = new StackPane(Icones.creer(p.icone(), 64));
        icone.getStyleClass().add("icone-nuit");
        illustration.getChildren().setAll(halo, disque, icone);

        HBox points = new HBox(8);
        for (int i = 0; i < PAGES.size(); i++) {
            Region r = new Region();
            r.getStyleClass().addAll("point-progression", i == n ? "actif" : "inactif");
            points.getChildren().add(r);
        }
        Label numero = Composants.legende((n + 1) + " / " + PAGES.size());
        HBox haut = new HBox(16, numero, points);
        haut.setAlignment(Pos.CENTER_LEFT);
        Label sur = new Label(p.surTitre()); sur.getStyleClass().add("presentation-sur-titre");
        Label t1 = new Label(p.titre1()); t1.getStyleClass().add("presentation-titre");
        Label t2 = new Label(p.titre2()); t2.getStyleClass().add("presentation-titre");
        Label texte = Composants.texte(p.texte());
        texte.setMaxWidth(560);
        VBox cartes = new VBox(10);
        for (Point pt : p.points()) cartes.getChildren().add(Composants.ligneListe(pt.icone(), pt.titre(), pt.texte(), null));
        Hyperlink passer = Composants.lien("Passer");
        passer.setOnAction(e -> surTerminer.run());
        Button suivant = Composants.bouton(p.bouton(), Composants.TypeBouton.PRINCIPAL, n == PAGES.size() - 1 ? "check" : null);
        suivant.setPrefWidth(220);
        suivant.setOnAction(e -> { if (index < PAGES.size() - 1) afficher(index + 1); else surTerminer.run(); });
        HBox bas = new HBox(passer, Composants.espaceur(), suivant);
        bas.setAlignment(Pos.CENTER_LEFT);
        droite.getChildren().setAll(haut, new VBox(2, sur, t1, t2), texte, cartes, bas);
    }
}
