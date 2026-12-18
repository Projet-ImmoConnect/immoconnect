package ci.immoconnect.backend.paiement;

import ci.immoconnect.commun.enums.Operateur;
import java.math.BigDecimal;

public interface PasserelleDePaiement {
    ReponseOperateur debiter(Operateur operateur, String numeroPayeur, BigDecimal montantFcfa, String reference);
}
