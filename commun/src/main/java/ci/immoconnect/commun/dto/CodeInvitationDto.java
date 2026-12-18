package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutCode;
import java.time.OffsetDateTime;

public record CodeInvitationDto(long id, String code, long logementId, String logement, String bien, String destinataire, OffsetDateTime creeLe, OffsetDateTime expireLe, StatutCode statut, Long locataireId, String locataire, String locataireTelephone, OffsetDateTime utiliseLe) { }
