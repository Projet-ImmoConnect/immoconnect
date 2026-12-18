package ci.immoconnect.client.ecrans.espace;

import ci.immoconnect.client.ui.FenetreConfirmation;
import ci.immoconnect.client.ui.Gabarit;
import ci.immoconnect.commun.enums.Role;
import java.util.function.Function;
import java.util.function.Supplier;
import javafx.scene.Parent;
import javafx.stage.Window;

final class Contexte {
    final Gabarit g;
    final Role role;
    final Runnable versConnexion;
    final Runnable versAccueilApplication;
    EcransCommuns communs;
    EcransProprietaire proprietaire;
    EcransLocataire locataire;

    Contexte(Gabarit g, Role role, Runnable versConnexion, Runnable versAccueilApplication) {
        this.g = g;
        this.role = role;
        this.versConnexion = versConnexion;
        this.versAccueilApplication = versAccueilApplication;
    }

    boolean estProprietaire() { return role == Role.PROPRIETAIRE; }

    void afficher(Parent p) { g.afficherEcran(p); }

    <T> void charger(String titre, Supplier<T> travail, Function<T, Parent> ecran) { Ui.charger(g, titre, travail, ecran, versConnexion); }

    void confirmer(FenetreConfirmation f) { g.confirmer(f); }

    Window fenetre() { return g.getScene() == null ? null : g.getScene().getWindow(); }

    void onglet(String libelle) { g.getNavigation().setActif(libelle); }
}
