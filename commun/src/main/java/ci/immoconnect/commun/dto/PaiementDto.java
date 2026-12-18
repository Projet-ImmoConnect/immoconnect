package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.Operateur;
import ci.immoconnect.commun.enums.StatutPaiement;
import ci.immoconnect.commun.enums.TypePaiement;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PaiementDto(long id, String reference, long contratId, String contratNumero, String logement, String locataire, String proprietaire, TypePaiement type, String periode, BigDecimal montantFcfa, Operateur operateur, String numeroPayeur, String nomPayeur, String referenceOperateur, StatutPaiement statut, OffsetDateTime initieLe, OffsetDateTime valideLe, Long recuId, String recuNumero) { }
