package ci.immoconnect.backendadmin.securite;

import ci.immoconnect.backendadmin.erreurs.ExceptionMetier;
import ci.immoconnect.commun.erreurs.CodeErreur;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;

@ApplicationScoped
public class ServiceJetonAdmin {
    private static final Duration DUREE = Duration.ofHours(4);
    private static final String EMETTEUR = "immoconnect-admin";
    private SecretKey cle;

    private SecretKey cle() {
        if (cle == null) {
            String valeur = System.getenv("IMMOCONNECT_CLE_JETON_ADMIN");
            if (valeur == null || valeur.length() < 32)
                throw new IllegalStateException("Variable IMMOCONNECT_CLE_JETON_ADMIN absente ou trop courte (32 caractères au moins).");
            if (valeur.equals(System.getenv("IMMOCONNECT_CLE_JETON")))
                throw new IllegalStateException("IMMOCONNECT_CLE_JETON_ADMIN doit être différente de IMMOCONNECT_CLE_JETON.");
            cle = Keys.hmacShaKeyFor(valeur.getBytes(StandardCharsets.UTF_8));
        }
        return cle;
    }

    public String creer(long administrateurId, boolean provisoire) {
        Instant maintenant = Instant.now();
        return Jwts.builder()
                .issuer(EMETTEUR)
                .subject(Long.toString(administrateurId))
                .claim("provisoire", provisoire)
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(maintenant.plus(DUREE)))
                .signWith(cle())
                .compact();
    }

    public Identite lire(String jeton) {
        try {
            Claims c = Jwts.parser().verifyWith(cle()).requireIssuer(EMETTEUR).build().parseSignedClaims(jeton).getPayload();
            return new Identite(Long.parseLong(c.getSubject()), Boolean.TRUE.equals(c.get("provisoire", Boolean.class)));
        } catch (JwtException | IllegalArgumentException e) {
            throw new ExceptionMetier(CodeErreur.NON_CONNECTE);
        }
    }

    public record Identite(long id, boolean provisoire) { }
}
