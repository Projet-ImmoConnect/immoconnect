package ci.immoconnect.commun.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratSaisie(long logementId, long locataireId, LocalDate debut, int dureeMois, BigDecimal loyerFcfa, BigDecimal chargesFcfa, int jourEcheance, BigDecimal cautionFcfa) { }
