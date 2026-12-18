package ci.immoconnect.commun.dto;

import java.time.OffsetDateTime;

public record MessageDto(long id, boolean moi, String auteur, String contenu, OffsetDateTime envoyeLe, boolean administration) { }
