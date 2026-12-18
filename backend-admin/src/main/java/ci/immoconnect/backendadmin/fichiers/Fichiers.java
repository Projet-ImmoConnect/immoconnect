package ci.immoconnect.backendadmin.fichiers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

public final class Fichiers {
    private Fichiers() { }

    public static Path racine() {
        String data = System.getProperty("jboss.server.data.dir");
        return data != null ? Paths.get(data, "immoconnect-fichiers") : Paths.get(System.getProperty("user.home"), ".immoconnect", "fichiers");
    }

    public static String lireBase64(String relatif) {
        if (relatif == null) return null;
        Path p = racine().resolve(relatif).normalize();
        if (!p.startsWith(racine()) || !Files.isRegularFile(p)) return null;
        try { return Base64.getEncoder().encodeToString(Files.readAllBytes(p)); } catch (IOException e) { return null; }
    }
}
