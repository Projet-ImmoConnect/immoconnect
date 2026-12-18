package ci.immoconnect.client.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static final String PAR_DEFAUT = "http://localhost:8080/immoconnect/api";
    private static final String CHEMIN_API = "/immoconnect/api";
    private static final Path FICHIER_UTILISATEUR = Path.of(System.getProperty("user.home"), ".immoconnect", "immoconnect.properties");
    private static String adresse;

    private Config() { }

    public static synchronized void utiliser(String a) {
        adresse = sansBarreFinale(a);
    }

    public static synchronized String adresseBackend() {
        if (adresse == null) {
            String a = System.getProperty("immoconnect.adresse");
            if (a == null || a.isBlank()) a = lireFichier(FICHIER_UTILISATEUR);
            if (a == null || a.isBlank()) a = lireFichier(Path.of("immoconnect.properties"));
            if (a == null || a.isBlank()) a = lireFichier(Path.of("client", "immoconnect.properties"));
            if (a == null || a.isBlank()) a = PAR_DEFAUT;
            adresse = sansBarreFinale(a.trim());
        }
        return adresse;
    }

    public static synchronized String enregistrer(String saisie) {
        String a = saisie == null ? "" : saisie.trim();
        if (!a.startsWith("http://") && !a.startsWith("https://"))
            throw new IllegalArgumentException("L'adresse doit commencer par http:// ou https://.");
        a = sansBarreFinale(a);
        if (!a.endsWith(CHEMIN_API)) a = a + CHEMIN_API;
        Properties p = new Properties();
        p.setProperty("adresse.backend", a);
        try {
            Files.createDirectories(FICHIER_UTILISATEUR.getParent());
            try (OutputStream out = Files.newOutputStream(FICHIER_UTILISATEUR)) {
                p.store(out, "Adresse du serveur IMMOConnect, choisie dans l'application");
            }
        } catch (IOException e) { }
        adresse = a;
        return a;
    }

    private static String sansBarreFinale(String a) {
        return a.endsWith("/") ? a.substring(0, a.length() - 1) : a;
    }

    private static String lireFichier(Path f) {
        if (!Files.isRegularFile(f)) return null;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
            return p.getProperty("adresse.backend");
        } catch (IOException e) {
            return null;
        }
    }
}
