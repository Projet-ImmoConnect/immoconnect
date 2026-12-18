package ci.immoconnect.client.ecrans.espace;

import ci.immoconnect.client.services.ServiceException;
import ci.immoconnect.client.services.Session;
import ci.immoconnect.client.services.Taches;
import ci.immoconnect.client.ui.Composants.Statut;
import ci.immoconnect.client.ui.Composants.TypeBouton;
import ci.immoconnect.client.ui.Composants;
import ci.immoconnect.client.ui.Formats;
import ci.immoconnect.client.ui.Gabarit;
import ci.immoconnect.client.ui.Icones;
import ci.immoconnect.commun.dto.FichierDto;
import ci.immoconnect.commun.enums.*;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.StringConverter;
import javax.imageio.ImageIO;

public final class Ui {
    public static final ZoneId ABIDJAN = ZoneId.of("Africa/Abidjan");
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter JOUR_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] MOIS = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};

    private Ui() { }

    public static <T> void charger(Gabarit g, String titre, Supplier<T> travail, Function<T, Parent> ecran, Runnable siSessionExpiree) {
        g.afficherEcran(new VBox(24, Composants.titre(titre), attente("Chargement...")));
        Taches.lancer(travail, (T r) -> g.afficherEcran(ecran.apply(r)), ex -> {
            if (!Session.ouverte() && siSessionExpiree != null) { siSessionExpiree.run(); return; }
            Button b = Composants.bouton("Réessayer", TypeBouton.PRINCIPAL);
            b.setOnAction(e -> charger(g, titre, travail, ecran, siSessionExpiree));
            g.afficherEcran(new VBox(24, Composants.titre(titre), Composants.etatVide("alert", "Chargement impossible", ex.getMessage(), b)));
        });
    }

    public static HBox attente(String texte) {
        ProgressIndicator p = new ProgressIndicator();
        p.setPrefSize(28, 28);
        HBox h = new HBox(12, p, Composants.texte(texte));
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    public static <T> void agir(Button bouton, Label erreur, Supplier<T> travail, Consumer<T> succes) {
        if (bouton != null) bouton.setDisable(true);
        cacher(erreur);
        Taches.lancer(travail, (T r) -> { if (bouton != null) bouton.setDisable(false); succes.accept(r); },
                (ServiceException ex) -> { if (bouton != null) bouton.setDisable(false); montrer(erreur, ex.getMessage()); });
    }

    public static Label ligneErreur() {
        Label l = new Label();
        l.getStyleClass().add("message-erreur");
        l.setWrapText(true);
        l.setGraphic(Icones.creer("alert", 14));
        cacher(l);
        return l;
    }

    public static void montrer(Label l, String texte) {
        if (l == null) return;
        l.setText(texte);
        l.setVisible(true);
        l.setManaged(true);
    }

    public static void cacher(Label l) {
        if (l == null) return;
        l.setVisible(false);
        l.setManaged(false);
    }

    public static Hyperlink retour(String texte, Runnable action) {
        Hyperlink h = Composants.lien("← " + texte);
        h.setOnAction(e -> action.run());
        return h;
    }

    public static VBox carte(Node... contenu) {
        VBox v = new VBox(14, contenu);
        v.getStyleClass().add("carte");
        return v;
    }

    public static VBox colonne(double largeur, Node... contenu) {
        VBox v = new VBox(14, contenu);
        v.setPrefWidth(largeur);
        HBox.setHgrow(v, Priority.ALWAYS);
        return v;
    }

    public static HBox rangee(Node... n) {
        HBox h = new HBox(14, n);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    public static VBox liste(List<HBox> lignes) { return Composants.liste(lignes.toArray(new HBox[0])); }

    public static HBox ligneCliquable(String icone, String titre, String sous, Node droite, Runnable action) {
        HBox d = new HBox(10);
        d.setAlignment(Pos.CENTER_RIGHT);
        if (droite != null) d.getChildren().add(droite);
        d.getChildren().add(Icones.creer("chev", 20));
        HBox h = Composants.ligneListe(icone, titre, sous, d);
        h.setOnMouseClicked(e -> action.run());
        h.setStyle("-fx-cursor: hand;");
        return h;
    }

    public static VBox vide(String icone, String titre, String texte) { return Composants.etatVide(icone, titre, texte, null); }

    public static TextField saisie(String invite) {
        TextField t = new TextField();
        t.setPromptText(invite);
        return t;
    }

    public static TextArea zoneTexte(String invite, int lignes) {
        TextArea t = new TextArea();
        t.setPromptText(invite);
        t.setPrefRowCount(lignes);
        t.setWrapText(true);
        return t;
    }

    public static <T> ComboBox<T> liste(String invite, List<T> valeurs, Function<T, String> libelle) {
        ComboBox<T> c = new ComboBox<>();
        c.getItems().setAll(valeurs);
        c.setPromptText(invite);
        c.setMaxWidth(Double.MAX_VALUE);
        c.setConverter(new StringConverter<>() {
            public String toString(T t) { return t == null ? "" : libelle.apply(t); }
            public T fromString(String s) { return null; }
        });
        return c;
    }

    public static VBox champ(String etiquette, Control saisie, String aide) {
        Label l = new Label(etiquette);
        l.getStyleClass().add("etiquette");
        VBox v = new VBox(6, l, saisie);
        if (aide != null) { Label a = new Label(aide); a.getStyleClass().add("aide"); a.setWrapText(true); v.getChildren().add(a); }
        v.getStyleClass().add("champ");
        return v;
    }

    public static String m(BigDecimal b) { return Formats.montant(b == null ? 0 : b.longValue()); }

    public static BigDecimal nombre(String s) {
        if (s == null) return null;
        String c = s.replaceAll("[\\s\u00A0\u202F]", "").replace(",", ".").replaceAll("[^0-9.]", "");
        if (c.isEmpty()) return null;
        try { return new BigDecimal(c); } catch (NumberFormatException e) { return null; }
    }

    public static Integer entier(String s) {
        BigDecimal b = nombre(s);
        return b == null ? null : b.intValue();
    }

    public static String date(LocalDate d) { return d == null ? "" : d.format(JOUR); }
    public static String date(OffsetDateTime d) { return d == null ? "" : d.atZoneSameInstant(ABIDJAN).format(JOUR); }
    public static String dateHeure(OffsetDateTime d) { return d == null ? "" : d.atZoneSameInstant(ABIDJAN).format(JOUR_HEURE); }
    public static String heure(OffsetDateTime d) {
        if (d == null) return "";
        var z = d.atZoneSameInstant(ABIDJAN);
        return z.toLocalDate().equals(LocalDate.now(ABIDJAN)) ? z.format(HEURE) : z.format(JOUR_HEURE);
    }

    public static String periode(String p) {
        if (p == null || p.length() != 7) return p == null ? "" : p;
        return MOIS[Integer.parseInt(p.substring(5)) - 1] + " " + p.substring(0, 4);
    }

    public static String tel(String t) { return t == null ? "" : Formats.telephone(t); }

    public static String libelle(TypeBien t) {
        return switch (t) {
            case IMMEUBLE -> "Immeuble"; case CITE -> "Cité"; case VILLA_MAISON -> "Villa ou maison"; case APPARTEMENT -> "Appartement";
            case STUDIO -> "Studio"; case CHAMBRE -> "Chambre"; case BOUTIQUE_BUREAU -> "Boutique ou bureau"; case MAGASIN_ENTREPOT -> "Magasin ou entrepôt";
        };
    }

    public static String icone(TypeBien t) {
        return switch (t) {
            case IMMEUBLE -> "building"; case CITE -> "home"; case VILLA_MAISON -> "home"; case APPARTEMENT -> "apt"; case STUDIO -> "studio";
            case CHAMBRE -> "bed"; case BOUTIQUE_BUREAU -> "store"; case MAGASIN_ENTREPOT -> "store";
        };
    }

    public static boolean plusieursLogements(TypeBien t) { return t == TypeBien.IMMEUBLE || t == TypeBien.CITE; }

    public static String libelle(Operateur o) {
        return switch (o) { case ORANGE_MONEY -> "Orange Money"; case MTN_MOMO -> "MTN MoMo"; case MOOV_MONEY -> "Moov Money"; case WAVE -> "Wave"; };
    }

    public static String libelle(CategorieReclamation c) {
        return switch (c) {
            case PANNE_REPARATION -> "Panne ou réparation"; case EAU_ELECTRICITE -> "Eau ou électricité"; case SECURITE -> "Sécurité";
            case VOISINAGE -> "Voisinage"; case AUTRE -> "Autre";
        };
    }

    public static String libelle(TypePiece t) {
        return switch (t) {
            case CNI -> "Carte nationale d’identité"; case PASSEPORT -> "Passeport"; case ADU -> "Attestation d’attribution (ADU)";
            case ACD -> "Arrêté de concession définitive (ACD)"; case TITRE_FONCIER -> "Titre foncier"; case JUSTIFICATIF_DOMICILE -> "Justificatif de domicile";
            case BULLETIN_SALAIRE -> "Bulletin de salaire";
        };
    }

    public static Label badge(StatutBien s) {
        return switch (s) { case PUBLIE -> Composants.badge("Publié", Statut.PAYE); case BROUILLON -> Composants.badge("Brouillon", Statut.INFO);
            case RETIRE -> Composants.badge("Retiré", Statut.REFUS); };
    }

    public static Label badge(StatutLogement s) {
        return s == StatutLogement.OCCUPE ? Composants.badge("Occupé", Statut.PAYE) : Composants.badge("Libre", Statut.INFO);
    }

    public static Label badge(StatutCode s) {
        return switch (s) {
            case CREE -> Composants.badge("En attente du locataire", Statut.INFO); case UTILISE -> Composants.badge("À confirmer", Statut.ATTENTE);
            case CONFIRME -> Composants.badge("Confirmé", Statut.PAYE); case EXPIRE -> Composants.badge("Expiré", Statut.REFUS);
            case ANNULE -> Composants.badge("Annulé", Statut.REFUS); case REFUSE -> Composants.badge("Refusé", Statut.REFUS);
        };
    }

    public static Label badge(StatutContrat s) {
        return switch (s) {
            case BROUILLON -> Composants.badge("Brouillon", Statut.INFO); case PROPOSE -> Composants.badge("À accepter", Statut.ATTENTE);
            case ACCEPTE -> Composants.badge("Accepté", Statut.PAYE); case TERMINE -> Composants.badge("Terminé", Statut.INFO);
            case REFUSE -> Composants.badge("Refusé", Statut.REFUS); case RESILIE -> Composants.badge("Résilié", Statut.REFUS);
        };
    }

    public static Label badge(StatutEcheance s) {
        return switch (s) {
            case A_VENIR -> Composants.badge("À venir", Statut.INFO); case A_PAYER -> Composants.badge("À payer", Statut.ATTENTE);
            case PAYE -> Composants.badge("Payé", Statut.PAYE); case EN_RETARD -> Composants.badge("En retard", Statut.REFUS);
        };
    }

    public static Label badge(StatutPaiement s) {
        return switch (s) { case VALIDE -> Composants.badge("Validé", Statut.PAYE); case INITIE -> Composants.badge("En cours", Statut.ATTENTE);
            case ECHOUE -> Composants.badge("Échoué", Statut.REFUS); };
    }

    public static Label badge(StatutReclamation s) {
        return switch (s) {
            case ENVOYEE -> Composants.badge("Envoyée", Statut.INFO); case VUE -> Composants.badge("Vue", Statut.INFO);
            case EN_COURS -> Composants.badge("En cours", Statut.ATTENTE); case RESOLUE -> Composants.badge("Résolue", Statut.PAYE);
            case CLOTUREE -> Composants.badge("Clôturée", Statut.PAYE); case ROUVERTE -> Composants.badge("Rouverte", Statut.ATTENTE);
            case EN_LITIGE -> Composants.badge("En litige", Statut.REFUS);
        };
    }

    public static Label badge(StatutLitige s) {
        return switch (s) {
            case OUVERT -> Composants.badge("Ouvert", Statut.ATTENTE); case EN_MEDIATION -> Composants.badge("En médiation", Statut.INFO);
            case RESOLU_AMIABLE -> Composants.badge("Résolu à l’amiable", Statut.PAYE); case CLOS -> Composants.badge("Clos", Statut.PAYE);
            case SANS_ACCORD -> Composants.badge("Sans accord", Statut.REFUS);
        };
    }

    public static Label badge(StatutPiece s) {
        return switch (s) {
            case DEPOSEE -> Composants.badge("Déposée", Statut.INFO); case EN_VERIFICATION -> Composants.badge("En vérification", Statut.ATTENTE);
            case VERIFIEE -> Composants.badge("Vérifiée", Statut.PAYE); case REFUSEE -> Composants.badge("Refusée", Statut.REFUS);
        };
    }

    public static Label badge(StatutDemande s) {
        return switch (s) { case EN_ATTENTE -> Composants.badge("En attente", Statut.ATTENTE); case EN_COURS -> Composants.badge("En cours", Statut.INFO);
            case CLOSE -> Composants.badge("Close", Statut.PAYE); };
    }

    public static Label badge(StatutAbonnement s) {
        return switch (s) { case ACTIF -> Composants.badge("Actif", Statut.PAYE); case ESSAI -> Composants.badge("Essai", Statut.INFO);
            case EXPIRE -> Composants.badge("Expiré", Statut.REFUS); case SUSPENDU -> Composants.badge("Suspendu", Statut.REFUS); };
    }

    public static Label badge(StatutCompte s) {
        return switch (s) { case ACTIF -> Composants.badge("Actif", Statut.PAYE); case CREE -> Composants.badge("Non vérifié", Statut.INFO);
            case SUSPENDU -> Composants.badge("Suspendu", Statut.REFUS); case SUPPRIME -> Composants.badge("Supprimé", Statut.REFUS); };
    }

    public static Image image(String base64) {
        if (base64 == null) return null;
        try { return new Image(new ByteArrayInputStream(Base64.getDecoder().decode(base64))); } catch (RuntimeException e) { return null; }
    }

    public static StackPane vignette(String base64, double largeur, double hauteur) {
        Image i = image(base64);
        if (i == null) return Composants.zoneImage(largeur, hauteur, "image", null);
        ImageView v = new ImageView(i);
        v.setPreserveRatio(false);
        v.setFitWidth(largeur);
        v.setFitHeight(hauteur);
        Rectangle coin = new Rectangle(largeur, hauteur);
        coin.setArcWidth(16);
        coin.setArcHeight(16);
        v.setClip(coin);
        StackPane s = new StackPane(v);
        s.setMinSize(largeur, hauteur);
        s.setMaxSize(largeur, hauteur);
        return s;
    }

    public static String choisirPhoto(Window fenetre) {
        FileChooser f = new FileChooser();
        f.setTitle("Choisir une photo");
        f.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images (JPG, PNG)", "*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"));
        File fichier = f.showOpenDialog(fenetre);
        if (fichier == null) return null;
        return photoReduite(fichier);
    }

    public static String photoReduite(File fichier) {
        try {
            BufferedImage source = ImageIO.read(fichier);
            if (source == null) throw new ServiceException("FORMAT_FICHIER", "Format non accepté. Choisissez une image JPG ou PNG.", null);
            double ratio = Math.min(1.0, 1280.0 / Math.max(source.getWidth(), source.getHeight()));
            int w = Math.max(1, (int) Math.round(source.getWidth() * ratio));
            int h = Math.max(1, (int) Math.round(source.getHeight() * ratio));
            BufferedImage cible = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = cible.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, w, h);
            g.drawImage(source, 0, 0, w, h, null);
            g.dispose();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(cible, "jpg", out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new ServiceException("FORMAT_FICHIER", "Impossible de lire cette image.", null);
        }
    }

    public static String[] choisirPiece(Window fenetre) {
        FileChooser f = new FileChooser();
        f.setTitle("Choisir le document");
        f.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF ou image", "*.pdf", "*.PDF", "*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"));
        File fichier = f.showOpenDialog(fenetre);
        if (fichier == null) return null;
        if (fichier.getName().toLowerCase().endsWith(".pdf")) {
            try {
                if (fichier.length() > 2L * 1024 * 1024) throw new ServiceException("FICHIER_TROP_GROS", "Fichier trop lourd : 2 Mo au plus.", null);
                return new String[] {fichier.getName(), Base64.getEncoder().encodeToString(Files.readAllBytes(fichier.toPath()))};
            } catch (IOException e) {
                throw new ServiceException("FORMAT_FICHIER", "Impossible de lire ce fichier.", null);
            }
        }
        return new String[] {fichier.getName(), photoReduite(fichier)};
    }

    public static Path enregistrer(FichierDto f) {
        try {
            Path dossier = Paths.get(System.getProperty("user.home"), "Downloads");
            if (!Files.isDirectory(dossier)) dossier = Paths.get(System.getProperty("user.home"));
            Path cible = dossier.resolve(f.nom().replaceAll("[\\\\/:*?\"<>|]", "-"));
            Files.write(cible, Base64.getDecoder().decode(f.donnees()));
            Thread.ofVirtual().start(() -> {
                try { if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(cible.toFile()); } catch (Exception ignoree) { }
            });
            return cible;
        } catch (IOException | RuntimeException e) {
            throw new ServiceException("ERREUR_SERVEUR", "Impossible d’enregistrer le fichier.", null);
        }
    }

    public static Button boutonPdf(String texte, Supplier<FichierDto> source, Label message) {
        Button b = Composants.bouton(texte, TypeBouton.SECONDAIRE, "download");
        b.setOnAction(e -> agir(b, message, () -> enregistrer(source.get()), (Path p) -> {
            montrer(message, "Enregistré dans " + p.getParent().getFileName() + " : " + p.getFileName());
            message.getStyleClass().setAll("label", "aide");
        }));
        return b;
    }
}
