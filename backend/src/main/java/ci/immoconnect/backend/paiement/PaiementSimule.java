package ci.immoconnect.backend.paiement;

import ci.immoconnect.commun.enums.Operateur;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.security.SecureRandom;

@ApplicationScoped
public class PaiementSimule implements PasserelleDePaiement {
    private static final SecureRandom HASARD = new SecureRandom();

    @Override
    public ReponseOperateur debiter(Operateur operateur, String numeroPayeur, BigDecimal montantFcfa, String reference) {
        try { Thread.sleep(1200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        String prefixe = switch (operateur) { case ORANGE_MONEY -> "OM"; case MTN_MOMO -> "MTN"; case MOOV_MONEY -> "MOOV"; case WAVE -> "WV"; };
        return new ReponseOperateur(true, prefixe + "-" + (100_000_000_000L + Math.abs(HASARD.nextLong() % 900_000_000_000L)));
    }
}
