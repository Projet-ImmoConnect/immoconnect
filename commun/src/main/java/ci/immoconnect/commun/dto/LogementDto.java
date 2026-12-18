package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutContrat;
import ci.immoconnect.commun.enums.StatutLogement;
import ci.immoconnect.commun.enums.TypeBien;
import java.math.BigDecimal;

public record LogementDto(long id, long bienId, String bienNom, TypeBien bienType, String nom, String etage, Integer nombrePieces, BigDecimal surfaceM2, boolean meuble, BigDecimal loyerFcfa, BigDecimal chargesFcfa, int cautionMois, StatutLogement statut, Long locataireId, String locataire, Long contratId, StatutContrat contratStatut) { }
