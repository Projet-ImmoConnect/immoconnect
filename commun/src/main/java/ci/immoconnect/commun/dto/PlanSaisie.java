package ci.immoconnect.commun.dto;

import java.math.BigDecimal;

public record PlanSaisie(String nom, Integer biensMax, BigDecimal prixMensuelFcfa, int dureeMois, boolean actif) { }
