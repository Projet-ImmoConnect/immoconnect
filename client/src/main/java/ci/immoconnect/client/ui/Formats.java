package ci.immoconnect.client.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Formats {
    private static final char ESPACE_INSECABLE = ' ';
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    private Formats() { }

    public static String montant(long fcfa) {
        String brut = Long.toString(Math.abs(fcfa));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < brut.length(); i++) {
            if (i > 0 && (brut.length() - i) % 3 == 0) sb.append(ESPACE_INSECABLE);
            sb.append(brut.charAt(i));
        }
        return (fcfa < 0 ? "-" : "") + sb + ESPACE_INSECABLE + "FCFA";
    }

    public static String date(LocalDate d) { return d.format(DATE); }

    public static String dateHeure(LocalDateTime d) { return d.format(DATE_HEURE); }

    public static String telephone(String saisie) {
        String c = saisie == null ? "" : saisie.replaceAll("\\D", "");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < c.length(); i++) {
            if (i > 0 && i % 2 == 0) sb.append(' ');
            sb.append(c.charAt(i));
        }
        return sb.toString();
    }

    public static boolean telephoneValide(String saisie) {
        return saisie != null && saisie.replaceAll("\\D", "").length() == 10;
    }
}
