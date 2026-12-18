package ci.immoconnect.backend.pdf;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

public final class PdfSimple {
    private static final Charset WIN = Charset.forName("windows-1252");
    private final List<StringBuilder> pages = new ArrayList<>();
    private StringBuilder page;
    private double y;

    public PdfSimple() { nouvellePage(); }

    private void nouvellePage() {
        page = new StringBuilder();
        pages.add(page);
        y = 790;
    }

    private void ecrire(String texte, double x, double taille, boolean gras, String couleur) {
        if (y < 60) nouvellePage();
        page.append("BT ").append(couleur).append(" rg /").append(gras ? "F2" : "F1").append(' ')
            .append(fmt(taille)).append(" Tf ").append(fmt(x)).append(' ').append(fmt(y)).append(" Td (")
            .append(echapper(texte)).append(") Tj ET\n");
    }

    public PdfSimple titre(String t) { ecrire(t, 50, 20, true, "0.04 0.24 0.38"); y -= 30; return this; }
    public PdfSimple sousTitre(String t) { ecrire(t, 50, 13, true, "0.06 0.50 0.53"); y -= 22; return this; }

    public PdfSimple texte(String t) {
        for (String l : couper(t, 95)) { ecrire(l, 50, 11, false, "0.15 0.15 0.15"); y -= 16; }
        return this;
    }

    public PdfSimple ligne(String cle, String valeur) {
        List<String> v = couper(valeur == null ? "" : valeur, 60);
        ecrire(cle, 50, 11, false, "0.40 0.40 0.40");
        for (int i = 0; i < v.size(); i++) {
            ecrire(v.get(i), 230, 11, i == 0, "0.10 0.10 0.10");
            y -= 16;
        }
        if (v.isEmpty()) y -= 16;
        return this;
    }

    public PdfSimple espace() { y -= 12; return this; }

    public PdfSimple trait() {
        if (y < 60) nouvellePage();
        page.append("0.8 0.8 0.8 RG 0.8 w 50 ").append(fmt(y + 6)).append(" m 545 ").append(fmt(y + 6)).append(" l S\n");
        y -= 10;
        return this;
    }

    public String base64() { return Base64.getEncoder().encodeToString(octets()); }

    public byte[] octets() {
        List<byte[]> objets = new ArrayList<>();
        int n = pages.size();
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) kids.append(5 + 2 * i).append(" 0 R ");
        objets.add(ascii("<< /Type /Catalog /Pages 2 0 R >>"));
        objets.add(ascii("<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>"));
        objets.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
        objets.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"));
        for (int i = 0; i < n; i++) {
            StringBuilder contenu = new StringBuilder(pages.get(i));
            contenu.append("BT 0.5 0.5 0.5 rg /F1 9 Tf 50 30 Td (").append(echapper("IMMOConnect - page " + (i + 1) + " / " + n)).append(") Tj ET\n");
            byte[] flux = contenu.toString().getBytes(WIN);
            objets.add(ascii("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents "
                    + (6 + 2 * i) + " 0 R >>"));
            ByteArrayOutputStream f = new ByteArrayOutputStream();
            f.writeBytes(ascii("<< /Length " + flux.length + " >>\nstream\n"));
            f.writeBytes(flux);
            f.writeBytes(ascii("\nendstream"));
            objets.add(f.toByteArray());
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(ascii("%PDF-1.4\n"));
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < objets.size(); i++) {
            positions.add(out.size());
            out.writeBytes(ascii((i + 1) + " 0 obj\n"));
            out.writeBytes(objets.get(i));
            out.writeBytes(ascii("\nendobj\n"));
        }
        int xref = out.size();
        StringBuilder t = new StringBuilder("xref\n0 " + (objets.size() + 1) + "\n0000000000 65535 f \n");
        for (int p : positions) t.append(String.format("%010d 00000 n \n", p));
        t.append("trailer\n<< /Size ").append(objets.size() + 1).append(" /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF\n");
        out.writeBytes(ascii(t.toString()));
        return out.toByteArray();
    }

    private static byte[] ascii(String s) { return s.getBytes(WIN); }

    private static String fmt(double d) { return String.format(Locale.ROOT, "%.1f", d); }

    private static String echapper(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '\u202F' || c == '\u2009') c = ' ';
            if (c == '(' || c == ')' || c == '\\') b.append('\\');
            b.append(WIN.newEncoder().canEncode(c) ? c : '?');
        }
        return b.toString();
    }

    private static List<String> couper(String t, int max) {
        List<String> r = new ArrayList<>();
        for (String para : t.split("\n")) {
            StringBuilder l = new StringBuilder();
            for (String mot : para.split(" ")) {
                if (l.length() + mot.length() + 1 > max && l.length() > 0) { r.add(l.toString()); l.setLength(0); }
                if (l.length() > 0) l.append(' ');
                l.append(mot);
            }
            r.add(l.toString());
        }
        return r;
    }
}
