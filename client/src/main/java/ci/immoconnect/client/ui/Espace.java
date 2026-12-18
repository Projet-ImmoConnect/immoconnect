package ci.immoconnect.client.ui;

import java.util.List;

public enum Espace {
    PROPRIETAIRE("espace-proprietaire", "Espace Propriétaire", List.of(
            new EntreeNav("Accueil", "home"), new EntreeNav("Mes biens", "building"), new EntreeNav("Loyers", "banknote"),
            new EntreeNav("Messages", "message"), new EntreeNav("Profil", "user"))),
    LOCATAIRE("espace-locataire", "Espace Locataire", List.of(
            new EntreeNav("Accueil", "home"), new EntreeNav("Mes logements", "key"), new EntreeNav("Mes loyers", "banknote"),
            new EntreeNav("Messages", "message"), new EntreeNav("Profil", "user"))),
    ADMINISTRATEUR("espace-administrateur", "Administration", List.of(
            new EntreeNav("Tableau de bord", "dashboard"), new EntreeNav("Utilisateurs", "users"), new EntreeNav("Pièces", "filecheck"),
            new EntreeNav("Journal", "list"), new EntreeNav("Plus", "dots")));

    public record EntreeNav(String libelle, String icone) { }

    private final String classeCss;
    private final String libelle;
    private final List<EntreeNav> navigation;

    Espace(String classeCss, String libelle, List<EntreeNav> navigation) {
        this.classeCss = classeCss;
        this.libelle = libelle;
        this.navigation = navigation;
    }

    public String classeCss() { return classeCss; }
    public String libelle() { return libelle; }
    public List<EntreeNav> navigation() { return navigation; }
}
