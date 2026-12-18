package ci.immoconnect.client.services;

import ci.immoconnect.commun.erreurs.CodeErreur;

public class ServiceException extends RuntimeException {
    private final String code;
    private final String champ;

    public ServiceException(String code, String message, String champ) {
        super(message);
        this.code = code;
        this.champ = champ;
    }

    public static ServiceException de(CodeErreur c) { return new ServiceException(c.name(), c.message(), null); }

    public String code() { return code; }
    public String champ() { return champ; }
    public boolean est(CodeErreur c) { return c.name().equals(code); }
}
