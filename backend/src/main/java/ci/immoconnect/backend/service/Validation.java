package ci.immoconnect.backend.service;

import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.commun.erreurs.CodeErreur;
import java.util.regex.Pattern;

public final class Validation {
    private static final Pattern TELEPHONE = Pattern.compile("^[0-9]{10}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private Validation() { }

    public static String telephone(String t) {
        String v = t == null ? "" : t.replaceAll("\\s", "");
        if (!TELEPHONE.matcher(v).matches()) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "telephone");
        return v;
    }
    public static String emailFacultatif(String e) {
        if (e == null || e.isBlank()) return null;
        String v = e.trim();
        if (!EMAIL.matcher(v).matches() || v.length() > 150) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, "email");
        return v;
    }
    public static String texte(String t, String champ, int max) {
        if (t == null || t.isBlank() || t.trim().length() > max) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, champ);
        return t.trim();
    }
    public static String motDePasse(String m, String champ) {
        if (m == null || m.length() < 8 || !m.matches(".*[A-Za-z].*") || !m.matches(".*[0-9].*"))
            throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, champ);
        return m;
    }
}
