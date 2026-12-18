package ci.immoconnect.commun.dto;

import java.math.BigDecimal;

public record LogementSaisie(String nom, String etage, Integer nombrePieces, BigDecimal surfaceM2, boolean meuble, BigDecimal loyerFcfa, BigDecimal chargesFcfa, int cautionMois) { }
