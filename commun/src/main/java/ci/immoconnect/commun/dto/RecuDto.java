package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.TypeRecu;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RecuDto(long id, String numero, TypeRecu type, String codeVerification, OffsetDateTime genereLe, long paiementId, String paiementReference, BigDecimal montantFcfa, String periode, String logement, String locataire, int telechargements) { }
