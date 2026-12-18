package ci.immoconnect.client.ecrans.espace;

import ci.immoconnect.client.services.Session;
import ci.immoconnect.client.ui.BandeauVisite;
import ci.immoconnect.client.ui.Composants.Statut;
import ci.immoconnect.client.ui.Composants.TypeBouton;
import ci.immoconnect.client.ui.Composants;
import ci.immoconnect.client.ui.Espace;
import ci.immoconnect.client.ui.FenetreCreerCompte;
import ci.immoconnect.client.ui.Formats;
import ci.immoconnect.client.ui.Gabarit;
import ci.immoconnect.commun.dto.Profil;
import ci.immoconnect.commun.enums.Role;
import java.util.function.Consumer;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class EcransEspace {
    private final Consumer<Parent> afficheur;
    private final Runnable versConnexion;
    private final Runnable versInscription;
    private final Runnable versAccueilApplication;

    public EcransEspace(Consumer<Parent> afficheur, Runnable versConnexion, Runnable versInscription, Runnable versAccueilApplication) {
        this.afficheur = afficheur;
        this.versConnexion = versConnexion;
        this.versInscription = versInscription;
        this.versAccueilApplication = versAccueilApplication;
    }

    public void ouvrir(Profil p) {
        Espace espace = p.role() == Role.LOCATAIRE ? Espace.LOCATAIRE : Espace.PROPRIETAIRE;
        Gabarit g = new Gabarit(espace, Session.initiales());
        Contexte c = new Contexte(g, p.role(), versConnexion, versAccueilApplication);
        c.communs = new EcransCommuns(c);
        c.proprietaire = new EcransProprietaire(c);
        c.locataire = new EcransLocataire(c);
        g.getBarreHaut().boutonNotifications().setOnAction(e -> c.communs.notifications());
        g.getBarreHaut().boutonAide().setOnAction(e -> c.communs.aide());
        g.getNavigation().setSurChoix(libelle -> ongletConnecte(c, libelle));
        afficheur.accept(g);
        ongletConnecte(c, "Accueil");
    }

    private void ongletConnecte(Contexte c, String libelle) {
        c.onglet(libelle);
        boolean proprietaire = c.estProprietaire();
        switch (libelle) {
            case "Mes biens" -> c.proprietaire.mesBiens();
            case "Loyers" -> c.proprietaire.loyers();
            case "Mes logements" -> c.locataire.mesLogements();
            case "Mes loyers" -> c.locataire.mesLoyers();
            case "Messages" -> c.communs.messagerie(null);
            case "Profil" -> c.communs.profil();
            default -> { if (proprietaire) c.proprietaire.accueil(); else c.locataire.accueil(); }
        }
    }

    public void visiter(Role role) {
        Espace espace = role == Role.LOCATAIRE ? Espace.LOCATAIRE : Espace.PROPRIETAIRE;
        Gabarit g = new Gabarit(espace, "?");
        g.afficherBandeauVisite(new BandeauVisite(role == Role.LOCATAIRE ? "visite locataire" : "visite propriétaire")
                .surConnexion(versConnexion).surCreationCompte(versInscription));
        g.getNavigation().setSurChoix(libelle -> ongletVisite(g, espace, libelle));
        afficheur.accept(g);
        ongletVisite(g, espace, "Accueil");
    }

    private void ongletVisite(Gabarit g, Espace espace, String libelle) {
        g.getNavigation().setActif(libelle);
        switch (libelle) {
            case "Accueil" -> g.afficherEcran(accueilVisite(g, espace));
            case "Profil" -> g.afficherEcran(profilVisite());
            default -> g.afficherEcran(ecranVide(libelle));
        }
    }

    private Parent ecranVide(String libelle) {
        String[] t = switch (libelle) {
            case "Mes biens" -> new String[] {"building", "Aucun bien publié", "Publiez un immeuble, une cité, une villa ou un magasin en 7 étapes, avec photos et logements."};
            case "Loyers" -> new String[] {"banknote", "Aucun loyer pour l’instant", "Vous suivez ici les loyers payés, à venir et en retard, avec les quittances."};
            case "Mes logements" -> new String[] {"key", "Aucun logement", "Saisissez le code reçu de votre propriétaire pour rejoindre votre logement."};
            case "Mes loyers" -> new String[] {"banknote", "Aucun loyer pour l’instant", "Payez par Mobile Money et gardez vos reçus en PDF."};
            case "Messages" -> new String[] {"message", "Aucune conversation", "Échangez avec votre propriétaire ou vos locataires, directement dans l’application."};
            default -> new String[] {"info", libelle, "Créez un compte pour utiliser cet écran."};
        };
        Button creer = Composants.bouton("Créer un compte pour commencer", TypeBouton.PRINCIPAL);
        creer.setOnAction(e -> versInscription.run());
        return new VBox(24, Composants.titre(libelle), Composants.etatVide(t[0], t[1], t[2], creer));
    }

    private Parent accueilVisite(Gabarit g, Espace espace) {
        VBox ecran = new VBox(36);
        if (espace == Espace.PROPRIETAIRE) {
            ecran.getChildren().add(Composants.titre("Bienvenue dans la visite", "Essayez comme un vrai propriétaire : votre espace est vide au départ."));
            ecran.getChildren().add(new HBox(18,
                    stat("Biens publiés", "0", "building"),
                    stat("Logements", "0", "home"),
                    stat("Loyers encaissés", Formats.montant(0), "banknote"),
                    stat("Loyers en retard", "0", "alert")));
            Button publier = Composants.bouton("Publier mon premier bien", TypeBouton.PRINCIPAL, "plus");
            publier.setOnAction(e -> proposerCompte(g, "Créez un compte pour publier un bien"));
            ecran.getChildren().add(ligneDepart(Composants.etatVide("building", "Vous n’avez encore aucun bien",
                    "Publiez un immeuble, une cité, une villa ou un magasin en quelques étapes. Vous pourrez ensuite inviter vos locataires.", publier),
                    new String[][] {{"1. Publier un bien", "Immeuble, cité, villa, magasin...", "building"},
                                    {"2. Inviter un locataire", "Un code par logement", "key"},
                                    {"3. Établir le contrat", "Le locataire l’accepte", "filecheck"}}));
        } else {
            ecran.getChildren().add(Composants.titre("Bienvenue dans la visite", "Essayez comme un vrai locataire : votre espace est vide au départ."));
            Button rejoindre = Composants.bouton("Rejoindre un logement", TypeBouton.PRINCIPAL, "key");
            rejoindre.setOnAction(e -> proposerCompte(g, "Créez un compte pour rejoindre un logement"));
            ecran.getChildren().add(ligneDepart(Composants.etatVide("key", "Vous n’avez pas encore de logement",
                    "Demandez le code d’invitation à votre propriétaire, puis saisissez-le ici pour rejoindre votre logement.", rejoindre),
                    new String[][] {{"1. Rejoindre votre logement", "Avec le code reçu", "key"},
                                    {"2. Accepter votre contrat", "Puis payer la caution", "filecheck"},
                                    {"3. Payer vos loyers", "Et garder vos reçus", "banknote"}}));
        }
        return ecran;
    }

    private Parent profilVisite() {
        Button creer = Composants.bouton("Créer un compte", TypeBouton.PRINCIPAL);
        creer.setOnAction(e -> versInscription.run());
        Button quitter = Composants.bouton("Quitter la visite", TypeBouton.SECONDAIRE);
        quitter.setOnAction(e -> versAccueilApplication.run());
        return new VBox(24, Composants.titre("Mon profil"),
                Composants.etatVide("user", "Vous visitez sans compte",
                        "Créez un compte gratuit pour enregistrer vos informations et agir pour de vrai.", creer), quitter);
    }

    private void proposerCompte(Gabarit g, String titre) {
        new FenetreCreerCompte(titre).surConnexion(versConnexion).surCreationCompte(versInscription).afficherDans(g);
    }

    private static VBox stat(String libelle, String valeur, String icone) {
        VBox v = Composants.statistique(libelle, valeur, icone, null, null);
        v.setPrefWidth(290);
        HBox.setHgrow(v, Priority.ALWAYS);
        return v;
    }

    private static HBox ligneDepart(VBox vide, String[][] etapes) {
        vide.setPrefWidth(720);
        HBox[] lignes = new HBox[etapes.length];
        for (int i = 0; i < etapes.length; i++)
            lignes[i] = Composants.ligneListe(etapes[i][2], etapes[i][0], etapes[i][1], Composants.badge("À faire", Statut.INFO));
        VBox col = new VBox(12, Composants.titreSection("Vos premières étapes"), Composants.liste(lignes));
        col.setPrefWidth(460);
        return new HBox(36, vide, col);
    }
}
