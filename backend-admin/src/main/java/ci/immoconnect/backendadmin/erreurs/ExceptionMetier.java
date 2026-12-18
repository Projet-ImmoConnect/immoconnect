package ci.immoconnect.backendadmin.erreurs;

import ci.immoconnect.commun.erreurs.CodeErreur;

public class ExceptionMetier extends RuntimeException {
    private final CodeErreur code;
    private final String champ;

    public ExceptionMetier(CodeErreur code) { this(code, null); }
    public ExceptionMetier(CodeErreur code, String champ) {
        super(code.name());
        this.code = code;
        this.champ = champ;
    }
    public CodeErreur code() { return code; }
    public String champ() { return champ; }
}
