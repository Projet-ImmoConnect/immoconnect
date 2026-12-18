package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutCode;
import ci.immoconnect.commun.enums.StatutContrat;
import ci.immoconnect.commun.enums.TypeBien;
import java.math.BigDecimal;

public record LogementLocataireDto(long codeId, StatutCode codeStatut, long logementId, String logement, String bien, TypeBien bienType, String adresse, String proprietaire, String proprietaireTelephone, BigDecimal loyerFcfa, BigDecimal chargesFcfa, int cautionMois, Integer nombrePieces, boolean meuble, Long contratId, StatutContrat contratStatut, Long conversationId) { }
