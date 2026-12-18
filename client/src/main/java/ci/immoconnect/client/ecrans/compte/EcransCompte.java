package ci.immoconnect.client.ecrans.compte;

import ci.immoconnect.client.services.ServiceComptes;
import ci.immoconnect.client.services.ServiceException;
import ci.immoconnect.client.services.Taches;
import ci.immoconnect.client.ui.Composants.TypeBouton;
import ci.immoconnect.client.ui.Composants;
import ci.immoconnect.client.ui.FenetreConfirmation;
import ci.immoconnect.client.ui.Formats;
import ci.immoconnect.client.ui.GabaritConnexion;
import ci.immoconnect.commun.dto.CodeSimule;
import ci.immoconnect.commun.dto.CompteCree;
import ci.immoconnect.commun.dto.Profil;
import ci.immoconnect.commun.dto.SessionOuverte;
import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.erreurs.CodeErreur;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class EcransCompte {
    private static final double LARGEUR = 420;

    private final Consumer<Parent> afficheur;
    private final Runnable surVisite;
    private final Consumer<Profil> surConnecte;

    public EcransCompte(Consumer<Parent> afficheur, Runnable surVisite, Consumer<Profil> surConnecte) {
        this.afficheur = afficheur;
        this.surVisite = surVisite;
        this.surConnecte = surConnecte;
    }

    public void accueil() {
        Button creer = large(Composants.bouton("Créer un compte", TypeBouton.PRINCIPAL));
        Button connecter = large(Composants.bouton("Me connecter", TypeBouton.SECONDAIRE));
        Button visiter = large(Composants.bouton("Visiter sans compte", TypeBouton.PLEIN, "eye"));
        creer.setOnAction(e -> choixProfil());
        connecter.setOnAction(e -> connexion(null, null));
        visiter.setOnAction(e -> surVisite.run());
        Label note = Composants.legende("La visite ne demande pas de compte : rien n’est enregistré.");
        note.setWrapText(true);
        afficher(formulaire(Composants.titre("Bienvenue sur IMMOConnect", "Gérez vos logements et vos loyers simplement."),
                creer, connecter, visiter, note));
    }

    public void choixProfil() {
        ToggleGroup groupe = new ToggleGroup();
        ToggleButton proprietaire = Composants.tuile("Propriétaire", "Je publie mes biens et je suis mes loyers", "building", groupe);
        ToggleButton locataire = Composants.tuile("Locataire", "Je rejoins mon logement avec un code", "key", groupe);
        proprietaire.setUserData(Role.PROPRIETAIRE);
        locataire.setUserData(Role.LOCATAIRE);
        large(proprietaire);
        large(locataire);
        proprietaire.setSelected(true);
        Composants.groupeObligatoire(groupe);
        Button continuer = large(Composants.bouton("Continuer", TypeBouton.PRINCIPAL));
        continuer.setOnAction(e -> inscription((Role) groupe.getSelectedToggle().getUserData(), null));
        afficher(formulaire(Composants.titre("Vous êtes…", "Choisissez votre profil pour continuer."),
                proprietaire, locataire, continuer, retour(this::accueil)));
    }

    public void inscription(Role role, String[] saisie) {
        TextField nomComplet = new TextField();
        nomComplet.setPromptText("Adjoua Koffi");
        TextField telephone = new TextField();
        telephone.setPromptText("07 00 00 00 00");
        TextField email = new TextField();
        email.setPromptText("adjoua@exemple.ci");
        PasswordField motDePasse = new PasswordField();
        motDePasse.setPromptText("8 caractères minimum");
        if (saisie != null) { nomComplet.setText(saisie[0]); telephone.setText(saisie[1]); email.setText(saisie[2]); }

        VBox cNom = Composants.champ("Nom complet", nomComplet, "user", null);
        VBox cTel = Composants.champ("Téléphone", telephone, "phone", null);
        VBox cMail = Composants.champ("E-mail (facultatif)", email, "mail", null);
        VBox cMdp = Composants.champ("Mot de passe", motDePasse, "lock", "Au moins 8 caractères, une lettre et un chiffre");
        cTel.setPrefWidth(200);
        cMail.setPrefWidth(200);
        HBox ligne = new HBox(20, cTel, cMail);
        Map<String, VBox> champs = new HashMap<>(Map.of("nom", cNom, "prenom", cNom, "telephone", cTel, "email", cMail, "motDePasse", cMdp));
        Label erreur = erreurGenerale();

        Button creer = large(Composants.bouton("Créer mon compte", TypeBouton.PRINCIPAL));
        GabaritConnexion[] gabarit = new GabaritConnexion[1];
        creer.setOnAction(e -> {
            effacer(champs, erreur);
            String[] np = separerNom(nomComplet.getText());
            boolean ok = true;
            if (np == null) { Composants.afficherErreur(cNom, "Saisissez votre prénom et votre nom."); ok = false; }
            if (!Formats.telephoneValide(telephone.getText())) { Composants.afficherErreur(cTel, "Numéro à 10 chiffres, par exemple 07 00 00 00 00."); ok = false; }
            if (!motDePasseValide(motDePasse.getText())) { Composants.afficherErreur(cMdp, "Au moins 8 caractères, une lettre et un chiffre."); ok = false; }
            if (!ok) return;
            String tel = chiffres(telephone.getText());
            String mail = email.getText() == null || email.getText().isBlank() ? null : email.getText().trim();
            FenetreConfirmation f = new FenetreConfirmation("Vérifiez vos informations")
                    .ajouterLigne("Profil", role == Role.PROPRIETAIRE ? "Propriétaire" : "Locataire")
                    .ajouterLigne("Nom complet", np[0] + " " + np[1])
                    .ajouterLigne("Téléphone", Formats.telephone(tel))
                    .ajouterLigne("E-mail", mail == null ? "Non renseigné" : mail)
                    .avertissement("Un code de vérification (simulé) sera envoyé à ce numéro.")
                    .boutonConfirmer("Créer mon compte", "check");
            f.surConfirmer(() -> {
                f.fermer();
                creer.setDisable(true);
                Taches.lancer(() -> ServiceComptes.inscrire(tel, mail, np[1], np[0], role, motDePasse.getText()),
                        (CompteCree c) -> verification(tel, c.codeSimule(), () -> inscription(role,
                                new String[] {nomComplet.getText(), telephone.getText(), email.getText()})),
                        ex -> { creer.setDisable(false); montrer(ex, champs, erreur); });
            });
            f.surModifier(f::fermer);
            gabarit[0].confirmer(f);
        });
        gabarit[0] = afficher(formulaire(Composants.titre("Créer mon compte", "Étape 1 sur 2 : vos informations"),
                cNom, ligne, cMdp, erreur, creer, retour(this::choixProfil)));
    }

    public void verification(String telephone, String codeSimule, Runnable modifierNumero) {
        List<TextField> cases = casesCode();
        HBox ligneCases = new HBox(12);
        ligneCases.getChildren().addAll(cases);
        Label demo = Composants.legende("");
        demo.setWrapText(true);
        Label erreur = erreurGenerale();
        Button renvoyer = Composants.bouton("Renvoyer le code", TypeBouton.PLEIN);
        Button valider = large(Composants.bouton("Valider", TypeBouton.PRINCIPAL));
        String[] code = {codeSimule};
        Timeline[] minuteur = new Timeline[1];
        Runnable demarrerMinuteur = () -> {
            if (minuteur[0] != null) minuteur[0].stop();
            int[] reste = {60};
            renvoyer.setDisable(true);
            demo.setText(texteDemo(code[0], reste[0]));
            minuteur[0] = new Timeline(new KeyFrame(Duration.seconds(1), ev -> {
                reste[0]--;
                demo.setText(texteDemo(code[0], reste[0]));
                if (reste[0] <= 0) renvoyer.setDisable(false);
            }));
            minuteur[0].setCycleCount(60);
            minuteur[0].play();
        };
        demarrerMinuteur.run();

        renvoyer.setOnAction(e -> {
            erreur.setVisible(false);
            Taches.lancer(() -> ServiceComptes.renvoyerCode(telephone),
                    (CodeSimule c) -> { code[0] = c.code(); cases.forEach(TextField::clear); demarrerMinuteur.run(); },
                    ex -> montrer(ex, Map.of(), erreur));
        });
        valider.setOnAction(e -> {
            erreur.setVisible(false);
            StringBuilder sb = new StringBuilder();
            cases.forEach(c -> sb.append(c.getText()));
            if (sb.length() != 6) { montrerTexte(erreur, "Saisissez les 6 chiffres du code."); return; }
            valider.setDisable(true);
            Taches.lancer(() -> ServiceComptes.verifier(telephone, sb.toString()),
                    (SessionOuverte s) -> { if (minuteur[0] != null) minuteur[0].stop(); surConnecte.accept(s.profil()); },
                    ex -> { valider.setDisable(false); montrer(ex, Map.of(), erreur); });
        });
        cases.get(5).setOnAction(e -> valider.fire());
        Hyperlink modifier = Composants.lien("Modifier mon numéro");
        modifier.setOnAction(e -> { if (minuteur[0] != null) minuteur[0].stop(); modifierNumero.run(); });
        HBox bas = new HBox(16, renvoyer, modifier);
        bas.setAlignment(Pos.CENTER_LEFT);
        afficher(formulaire(Composants.titre("Vérifiez votre téléphone", "Code à 6 chiffres envoyé au " + Formats.telephone(telephone)),
                ligneCases, demo, erreur, valider, bas));
        Platform.runLater(() -> cases.get(0).requestFocus());
    }

    public void connexion(String telephone, String info) {
        TextField identifiant = new TextField();
        identifiant.setPromptText("07 00 00 00 00");
        if (telephone != null) identifiant.setText(Formats.telephone(telephone));
        PasswordField motDePasse = new PasswordField();
        motDePasse.setPromptText("••••••••");
        VBox cId = Composants.champ("Téléphone", identifiant, "user", null);
        VBox cMdp = Composants.champ("Mot de passe", motDePasse, "lock", null);
        Map<String, VBox> champs = Map.of("telephone", cId, "motDePasse", cMdp);
        Label erreur = erreurGenerale();
        Hyperlink oubli = Composants.lien("Mot de passe oublié ?");
        oubli.setOnAction(e -> motDePasseOublie());
        Button connecter = large(Composants.bouton("Me connecter", TypeBouton.PRINCIPAL));
        connecter.setOnAction(e -> {
            effacer(champs, erreur);
            if (!Formats.telephoneValide(identifiant.getText())) { Composants.afficherErreur(cId, "Numéro à 10 chiffres, par exemple 07 00 00 00 00."); return; }
            if (motDePasse.getText().isEmpty()) { Composants.afficherErreur(cMdp, "Saisissez votre mot de passe."); return; }
            String tel = chiffres(identifiant.getText());
            connecter.setDisable(true);
            Taches.lancer(() -> ServiceComptes.connecter(tel, motDePasse.getText(), "CLIENT"),
                    (SessionOuverte s) -> surConnecte.accept(s.profil()),
                    ex -> {
                        connecter.setDisable(false);
                        if (ex.est(CodeErreur.CODE_EXPIRE)) {
                            Taches.lancer(() -> ServiceComptes.renvoyerCode(tel),
                                    (CodeSimule c) -> verification(tel, c.code(), () -> connexion(tel, null)),
                                    ex2 -> montrer(ex2, champs, erreur));
                        } else {
                            montrer(ex, champs, erreur);
                        }
                    });
        });
        motDePasse.setOnAction(e -> connecter.fire());
        Hyperlink creer = Composants.lien("Créer un compte");
        creer.setOnAction(e -> choixProfil());
        HBox pied = new HBox(6, Composants.legende("Pas encore de compte ?"), creer);
        pied.setAlignment(Pos.CENTER_LEFT);
        List<Node> blocs = new ArrayList<>(List.of(Composants.titre("Content de vous revoir", "Connectez-vous à votre espace.")));
        if (info != null) blocs.add(large(Composants.bandeau(info, false)));
        blocs.addAll(List.of(cId, cMdp, oubli, erreur, connecter, pied, retour(this::accueil)));
        afficher(formulaire(blocs.toArray(Node[]::new)));
    }

    public void motDePasseOublie() {
        TextField identifiant = new TextField();
        identifiant.setPromptText("07 00 00 00 00");
        VBox cId = Composants.champ("Téléphone", identifiant, "user", null);
        Label erreur = erreurGenerale();
        Button recevoir = large(Composants.bouton("Recevoir le code", TypeBouton.PRINCIPAL));
        recevoir.setOnAction(e -> {
            effacer(Map.of("telephone", cId), erreur);
            if (!Formats.telephoneValide(identifiant.getText())) { Composants.afficherErreur(cId, "Numéro à 10 chiffres, par exemple 07 00 00 00 00."); return; }
            String tel = chiffres(identifiant.getText());
            recevoir.setDisable(true);
            Taches.lancer(() -> ServiceComptes.motDePasseOublie(tel),
                    (CodeSimule c) -> nouveauMotDePasse(tel, c.code()),
                    ex -> { recevoir.setDisable(false); montrer(ex, Map.of("telephone", cId), erreur); });
        });
        identifiant.setOnAction(e -> recevoir.fire());
        Hyperlink retour = Composants.lien("Retour à la connexion");
        retour.setOnAction(e -> connexion(null, null));
        afficher(formulaire(Composants.titre("Mot de passe oublié", "Nous vous envoyons un code de vérification (simulé)."),
                cId, erreur, recevoir, retour));
    }

    private void nouveauMotDePasse(String telephone, String codeSimule) {
        TextField code = new TextField();
        code.setPromptText("6 chiffres");
        PasswordField nouveau = new PasswordField();
        nouveau.setPromptText("8 caractères minimum");
        VBox cCode = Composants.champ("Code reçu", code, "key", "Code de démonstration : " + codeSimule);
        VBox cMdp = Composants.champ("Nouveau mot de passe", nouveau, "lock", "Au moins 8 caractères, une lettre et un chiffre");
        Map<String, VBox> champs = Map.of("code", cCode, "nouveauMotDePasse", cMdp, "motDePasse", cMdp);
        Label erreur = erreurGenerale();
        Button valider = large(Composants.bouton("Changer mon mot de passe", TypeBouton.PRINCIPAL));
        valider.setOnAction(e -> {
            effacer(champs, erreur);
            if (!chiffres(code.getText()).matches("\\d{6}")) { Composants.afficherErreur(cCode, "Saisissez les 6 chiffres du code."); return; }
            if (!motDePasseValide(nouveau.getText())) { Composants.afficherErreur(cMdp, "Au moins 8 caractères, une lettre et un chiffre."); return; }
            valider.setDisable(true);
            Taches.lancer(() -> ServiceComptes.nouveauMotDePasse(telephone, chiffres(code.getText()), nouveau.getText()),
                    () -> connexion(telephone, "Votre mot de passe a été changé. Connectez-vous avec le nouveau."),
                    ex -> { valider.setDisable(false); montrer(ex, champs, erreur); });
        });
        Hyperlink retour = Composants.lien("Retour à la connexion");
        retour.setOnAction(e -> connexion(null, null));
        afficher(formulaire(Composants.titre("Nouveau mot de passe", "Code envoyé au " + Formats.telephone(telephone)),
                cCode, cMdp, erreur, valider, retour));
    }

    private GabaritConnexion afficher(VBox formulaire) {
        GabaritConnexion g = new GabaritConnexion(formulaire);
        afficheur.accept(g);
        return g;
    }

    static VBox formulaire(Node... blocs) {
        VBox v = new VBox(blocs);
        v.getStyleClass().add("formulaire");
        v.setMaxWidth(LARGEUR);
        v.setAlignment(Pos.CENTER_LEFT);
        return v;
    }

    private static <T extends Region> T large(T n) {
        n.setMaxWidth(Double.MAX_VALUE);
        n.setPrefWidth(LARGEUR);
        return n;
    }

    private static Hyperlink retour(Runnable action) {
        Hyperlink l = Composants.lien("Retour");
        l.setOnAction(e -> action.run());
        return l;
    }

    private static Label erreurGenerale() {
        Label l = new Label();
        l.getStyleClass().add("message-erreur");
        l.setWrapText(true);
        l.setVisible(false);
        l.setManaged(false);
        return l;
    }

    private static void montrerTexte(Label l, String texte) {
        l.setText(texte);
        l.setVisible(true);
        l.setManaged(true);
    }

    private static void montrer(ServiceException ex, Map<String, VBox> champs, Label erreur) {
        VBox champ = ex.champ() == null ? null : champs.get(ex.champ());
        if (champ != null) Composants.afficherErreur(champ, ex.getMessage());
        else montrerTexte(erreur, ex.getMessage());
    }

    private static void effacer(Map<String, VBox> champs, Label erreur) {
        champs.values().stream().distinct().forEach(Composants::effacerErreur);
        erreur.setVisible(false);
        erreur.setManaged(false);
    }

    private static List<TextField> casesCode() {
        List<TextField> cases = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            TextField c = new TextField();
            c.getStyleClass().add("case-code");
            c.setAccessibleText("Chiffre " + (i + 1) + " du code");
            cases.add(c);
        }
        for (int i = 0; i < 6; i++) {
            TextField c = cases.get(i);
            TextField suivante = i < 5 ? cases.get(i + 1) : null;
            TextField precedente = i > 0 ? cases.get(i - 1) : null;
            c.textProperty().addListener((obs, a, n) -> {
                String chiffres = n.replaceAll("\\D", "");
                if (chiffres.length() > 1) {
                    int k = cases.indexOf(c);
                    for (int j = 0; j < chiffres.length() && k + j < 6; j++) cases.get(k + j).setText(chiffres.substring(j, j + 1));
                    return;
                }
                if (!chiffres.equals(n)) { c.setText(chiffres); return; }
                if (chiffres.length() == 1 && suivante != null) suivante.requestFocus();
            });
            c.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.BACK_SPACE && c.getText().isEmpty() && precedente != null) precedente.requestFocus();
            });
        }
        return cases;
    }

    private static String texteDemo(String code, int reste) {
        String debut = "Code de démonstration : " + code + ". ";
        return reste > 0 ? debut + String.format("Renvoyer le code dans 00:%02d", reste) : debut + "Vous pouvez demander un nouveau code.";
    }

    static String[] separerNom(String nomComplet) {
        if (nomComplet == null) return null;
        String t = nomComplet.trim().replaceAll("\\s+", " ");
        int i = t.indexOf(' ');
        if (i <= 0) return null;
        return new String[] {t.substring(0, i), t.substring(i + 1)};
    }

    static boolean motDePasseValide(String m) {
        return m != null && m.length() >= 8 && m.matches(".*\\p{L}.*") && m.matches(".*\\d.*");
    }

    static String chiffres(String s) { return s == null ? "" : s.replaceAll("\\D", ""); }
}
