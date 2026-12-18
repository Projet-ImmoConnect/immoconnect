package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutEcheance;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EcheanceDto(long id, long contratId, String contratNumero, String logement, String locataire, String periode, BigDecimal montantFcfa, LocalDate dateLimite, StatutEcheance statut, Long paiementId) { }
