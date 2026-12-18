package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutAbonnement;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AbonnementDto(Long id, long planId, String plan, StatutAbonnement statut, LocalDate debut, LocalDate fin, String referencePaiement, Integer biensMax, long biensPublies, String proprietaire, BigDecimal prixMensuelFcfa) { }
