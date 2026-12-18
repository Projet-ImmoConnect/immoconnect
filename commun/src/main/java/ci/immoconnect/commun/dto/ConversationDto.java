package ci.immoconnect.commun.dto;

import java.time.OffsetDateTime;

public record ConversationDto(long id, String interlocuteur, String logement, String dernierMessage, OffsetDateTime derniereDate, long nonLus) { }
