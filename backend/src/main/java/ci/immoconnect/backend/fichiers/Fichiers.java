package ci.immoconnect.backend.fichiers;

import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.commun.erreurs.CodeErreur;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

public final class Fichiers {
    private Fichiers() { }

    public static Path racine() {
        String data = System.getProperty("jboss.server.data.dir");
        Path p = data != null ? Paths.get(data, "immoconnect-fichiers")
                : Paths.get(System.getProperty("user.home"), ".immoconnect", "fichiers");
        try { Files.createDirectories(p); } catch (IOException e) { throw new UncheckedIOException(e); }
        return p;
    }

    public static String enregistrer(String dossier, String base64, int tailleMaxMo, boolean pdfAccepte) {
        if (base64 == null || base64.isBlank()) throw new ExceptionMetier(CodeErreur.FORMAT_FICHIER);
        byte[] octets;
        try {
            String b = base64.contains(",") && base64.startsWith("data:") ? base64.substring(base64.indexOf(',') + 1) : base64;
            octets = Base64.getMimeDecoder().decode(b);
        } catch (IllegalArgumentException e) {
            throw new ExceptionMetier(CodeErreur.FORMAT_FICHIER);
        }
        if (octets.length > tailleMaxMo * 1024L * 1024L)
            throw new ExceptionMetier(CodeErreur.FICHIER_TROP_GROS, null, "{max}", String.valueOf(tailleMaxMo));
        String ext = extension(octets);
        if (ext == null || ("pdf".equals(ext) && !pdfAccepte)) throw new ExceptionMetier(CodeErreur.FORMAT_FICHIER);
        String relatif = dossier + "/" + UUID.randomUUID() + "." + ext;
        Path cible = racine().resolve(relatif);
        try {
            Files.createDirectories(cible.getParent());
            Files.write(cible, octets);
        } catch (IOException e) {
            throw new ExceptionMetier(CodeErreur.ERREUR_SERVEUR);
        }
        return relatif;
    }

    public static String lireBase64(String relatif) {
        if (relatif == null) return null;
        Path p = racine().resolve(relatif).normalize();
        if (!p.startsWith(racine()) || !Files.isRegularFile(p)) return null;
        try { return Base64.getEncoder().encodeToString(Files.readAllBytes(p)); } catch (IOException e) { return null; }
    }

    public static void supprimer(String relatif) {
        if (relatif == null) return;
        try { Files.deleteIfExists(racine().resolve(relatif).normalize()); } catch (IOException ignoree) { }
    }

    private static String extension(byte[] o) {
        if (o.length > 3 && (o[0] & 0xFF) == 0xFF && (o[1] & 0xFF) == 0xD8 && (o[2] & 0xFF) == 0xFF) return "jpg";
        if (o.length > 8 && (o[0] & 0xFF) == 0x89 && o[1] == 'P' && o[2] == 'N' && o[3] == 'G') return "png";
        if (o.length > 4 && o[0] == '%' && o[1] == 'P' && o[2] == 'D' && o[3] == 'F') return "pdf";
        return null;
    }
}
