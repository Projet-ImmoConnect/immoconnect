package ci.immoconnect.client.services;

import ci.immoconnect.commun.dto.Profil;
import ci.immoconnect.commun.dto.SessionOuverte;

public final class Session {
    private static String jeton;
    private static Profil profil;

    private Session() { }

    public static synchronized void ouvrir(SessionOuverte s) { jeton = s.jeton(); profil = s.profil(); }
    public static synchronized void ouvrirJeton(String j) { jeton = j; profil = null; }
    public static synchronized void mettreAJour(Profil p) { profil = p; }
    public static synchronized void fermer() { jeton = null; profil = null; }
    public static synchronized String jeton() { return jeton; }
    public static synchronized Profil profil() { return profil; }
    public static synchronized boolean ouverte() { return jeton != null; }

    public static synchronized String initiales() {
        if (profil == null) return "?";
        String p = profil.prenom() == null || profil.prenom().isBlank() ? "" : profil.prenom().substring(0, 1);
        String n = profil.nom() == null || profil.nom().isBlank() ? "" : profil.nom().substring(0, 1);
        return (p + n).toUpperCase();
    }
}
