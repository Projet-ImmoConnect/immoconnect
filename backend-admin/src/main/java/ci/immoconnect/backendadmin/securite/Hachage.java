package ci.immoconnect.backendadmin.securite;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class Hachage {
    private static final int COUT = 12;

    public String hacher(String secret) {
        return BCrypt.withDefaults().hashToString(COUT, secret.toCharArray());
    }

    public boolean verifier(String secret, String hache) {
        if (secret == null || hache == null) return false;
        return BCrypt.verifyer().verify(secret.toCharArray(), hache).verified;
    }
}
