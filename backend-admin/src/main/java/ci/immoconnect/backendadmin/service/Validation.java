package ci.immoconnect.backendadmin.service;

import ci.immoconnect.backendadmin.erreurs.ExceptionMetier;
import ci.immoconnect.commun.erreurs.CodeErreur;

public final class Validation {
    private Validation() { }

    public static String telephone(String t) {
        String c = t == null ? "" : t.replaceAll("\\s", "");
        if (!c.matches("\\d{10}")) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "telephone");
        return c;
    }

    public static String texte(String t, String champ, int max) {
        if (t == null || t.isBlank() || t.trim().length() > max) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, champ);
        return t.trim();
    }

    public static void motDePasse(String m, String champ) {
        if (m == null || m.length() < 10 || !m.matches(".*\\p{L}.*") || !m.matches(".*\\d.*"))
            throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, champ);
    }
}
