package ci.immoconnect.commun.dto;

import java.math.BigDecimal;

public record PlanDto(long id, String nom, Integer biensMax, BigDecimal prixMensuelFcfa, int dureeMois, boolean actif, long abonnes) { }
