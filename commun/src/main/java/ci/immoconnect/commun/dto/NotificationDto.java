package ci.immoconnect.commun.dto;

import java.time.OffsetDateTime;

public record NotificationDto(long id, String type, String texte, String objetType, Long objetId, boolean lue, OffsetDateTime creeeLe) { }
