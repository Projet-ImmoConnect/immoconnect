package ci.immoconnect.client;

import ci.immoconnect.client.ecrans.compte.EcransCompte;
import ci.immoconnect.client.ecrans.espace.EcransEspace;
import ci.immoconnect.client.services.ServiceComptes;
import ci.immoconnect.client.services.Session;
import ci.immoconnect.client.services.Taches;
import ci.immoconnect.client.ui.Composants.TypeBouton;
import ci.immoconnect.client.ui.Composants;
import ci.immoconnect.client.ui.EcranDemarrage;
import ci.immoconnect.client.ui.EcransPresentation;
import ci.immoconnect.client.ui.GabaritConnexion;
import ci.immoconnect.client.ui.Theme;
import ci.immoconnect.commun.dto.Etat;
import ci.immoconnect.commun.enums.Role;
import java.util.prefs.Preferences;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ImmoConnectApplication extends Application {
    private static final String CLE_PRESENTATION = "presentation-vue";

    private Scene scene;
    private EcransCompte compte;
    private EcransEspace espace;

    @Override
    public void start(Stage stage) {
        Theme.chargerPolices();
        scene = new Scene(new StackPane(), 1280, 720);
        Theme.appliquer(scene);
        compte = new EcransCompte(this::afficher, this::choixVisite, p -> espace.ouvrir(p));
        espace = new EcransEspace(this::afficher, () -> compte.connexion(null, null), compte::choixProfil, compte::accueil);
        stage.setTitle("IMMOConnect");
        stage.getIcons().add(Theme.image("icone-application.png"));
        stage.setMinWidth(1280);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
        demarrer();
    }

    @Override
    public void stop() {
        if (Session.ouverte()) {
            try { ServiceComptes.deconnecter(); } catch (RuntimeException ignoree) { }
        }
    }

    private void afficher(Parent racine) {
        scene.setRoot(racine);
    }

    private void demarrer() {
        EcranDemarrage ecran = new EcranDemarrage();
        afficher(ecran);
        Taches.lancer(ServiceComptes::etat,
                (Etat e) -> {
                    if (!e.baseDisponible()) {
                        ecran.echec("La base de données ne répond pas. Vérifiez que PostgreSQL est démarré, puis réessayez.", this::demarrer);
                        return;
                    }
                    ecran.avancer(1);
                    apresDemarrage();
                },
                ex -> ecran.echec(ex.getMessage(), this::demarrer));
    }

    private void apresDemarrage() {
        Preferences prefs = Preferences.userNodeForPackage(ImmoConnectApplication.class);
        if (prefs.getBoolean(CLE_PRESENTATION, false)) {
            compte.accueil();
            return;
        }
        afficher(new EcransPresentation().surTerminer(() -> {
            prefs.putBoolean(CLE_PRESENTATION, true);
            compte.accueil();
        }));
    }

    private void choixVisite() {
        ToggleGroup groupe = new ToggleGroup();
        ToggleButton proprietaire = Composants.tuile("Visiter en propriétaire", "Publier des biens, inviter, suivre ses loyers", "building", groupe);
        ToggleButton locataire = Composants.tuile("Visiter en locataire", "Rejoindre un logement, payer, garder ses reçus", "key", groupe);
        proprietaire.setUserData(Role.PROPRIETAIRE);
        locataire.setUserData(Role.LOCATAIRE);
        for (ToggleButton t : new ToggleButton[] {proprietaire, locataire}) { t.setMaxWidth(Double.MAX_VALUE); t.setPrefWidth(420); }
        proprietaire.setSelected(true);
        Composants.groupeObligatoire(groupe);
        var info = Composants.bandeau("Vous découvrez l’application comme un nouvel utilisateur : votre espace est vide. "
                + "Rien n’est enregistré ; pour agir pour de vrai, il faudra créer un compte.", false);
        Button commencer = Composants.bouton("Commencer la visite", TypeBouton.PRINCIPAL, "eye");
        commencer.setMaxWidth(Double.MAX_VALUE);
        commencer.setOnAction(e -> espace.visiter((Role) groupe.getSelectedToggle().getUserData()));
        Hyperlink retour = Composants.lien("Retour");
        retour.setOnAction(e -> compte.accueil());
        VBox formulaire = new VBox(Composants.titre("Visiter IMMOConnect", "Choisissez ce que vous voulez découvrir."),
                proprietaire, locataire, info, commencer, retour);
        formulaire.getStyleClass().add("formulaire");
        formulaire.setAlignment(Pos.CENTER_LEFT);
        afficher(new GabaritConnexion(formulaire));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
