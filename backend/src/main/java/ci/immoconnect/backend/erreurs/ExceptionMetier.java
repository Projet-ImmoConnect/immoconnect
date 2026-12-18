package ci.immoconnect.backend.erreurs;

import ci.immoconnect.commun.erreurs.CodeErreur;

public class ExceptionMetier extends RuntimeException {
    private final CodeErreur code;
    private final String champ;
    private final String[] remplacements;

    public ExceptionMetier(CodeErreur code) { this(code, null); }

    public ExceptionMetier(CodeErreur code, String champ) {
        this(code, champ, new String[0]);
    }

    public ExceptionMetier(CodeErreur code, String champ, String... remplacements) {
        super(code.name());
        this.code = code;
        this.champ = champ;
        this.remplacements = remplacements == null ? new String[0] : remplacements;
    }

    public CodeErreur code() { return code; }
    public String champ() { return champ; }

    public String message() {
        String m = code.message();
        for (int i = 0; i + 1 < remplacements.length; i += 2) m = m.replace(remplacements[i], remplacements[i + 1]);
        return m;
    }
}
