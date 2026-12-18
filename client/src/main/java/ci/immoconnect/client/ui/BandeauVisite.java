package ci.immoconnect.client.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class BandeauVisite extends HBox {
    private final Hyperlink connexion = Composants.lien("Me connecter");
    private final Button creer = Composants.bouton("Créer un compte", Composants.TypeBouton.PLEIN);

    public BandeauVisite(String mode) {
        getStyleClass().add("bandeau-visite");
        Label texte = new Label("Mode découverte : " + mode + ". Rien n’est enregistré tant que vous n’avez pas de compte.");
        texte.getStyleClass().add("bandeau-visite-texte");
        HBox icone = new HBox(Icones.creer("eye", 20));
        icone.getStyleClass().add("icone-attente");
        getChildren().addAll(icone, texte, Composants.espaceur(), connexion, creer);
    }

    public BandeauVisite surConnexion(Runnable action) { connexion.setOnAction(e -> action.run()); return this; }
    public BandeauVisite surCreationCompte(Runnable action) { creer.setOnAction(e -> action.run()); return this; }
}
