package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutLitige;
import java.time.OffsetDateTime;
import java.util.List;

public record LitigeDto(long id, String reference, long logementId, String logement, String ouvertPar, String proprietaire, String locataire, String motif, StatutLitige statut, String notes, OffsetDateTime ouvertLe, OffsetDateTime closLe, Long reclamationId, List<MessageDto> messages) { }
