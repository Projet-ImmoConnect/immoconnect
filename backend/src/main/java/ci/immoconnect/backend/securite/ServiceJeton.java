package ci.immoconnect.backend.securite;

import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.commun.enums.Role;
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
public class ServiceJeton {
    private static final Duration DUREE = Duration.ofHours(8);
    private SecretKey cle;

    private SecretKey cle() {
        if (cle == null) {
            String valeur = System.getenv("IMMOCONNECT_CLE_JETON");
            if (valeur == null || valeur.length() < 32)
                throw new IllegalStateException("Variable IMMOCONNECT_CLE_JETON absente ou trop courte (32 caractères au moins).");
            cle = Keys.hmacShaKeyFor(valeur.getBytes(StandardCharsets.UTF_8));
        }
        return cle;
    }

    public String creer(long utilisateurId, Role role) {
        Instant maintenant = Instant.now();
        return Jwts.builder()
                .subject(Long.toString(utilisateurId))
                .claim("role", role.name())
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(maintenant.plus(DUREE)))
                .signWith(cle())
                .compact();
    }

    public Identite lire(String jeton) {
        try {
            Claims c = Jwts.parser().verifyWith(cle()).build().parseSignedClaims(jeton).getPayload();
            return new Identite(Long.parseLong(c.getSubject()), Role.valueOf(c.get("role", String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            throw new ExceptionMetier(CodeErreur.NON_CONNECTE);
        }
    }

    public record Identite(long id, Role role) { }
}
