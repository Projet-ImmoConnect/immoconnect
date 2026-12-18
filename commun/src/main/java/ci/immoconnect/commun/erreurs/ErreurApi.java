package ci.immoconnect.commun.erreurs;

public record ErreurApi(String code, String message, String champ) {
    public static ErreurApi de(CodeErreur c, String champ) { return new ErreurApi(c.name(), c.message(), champ); }
}
