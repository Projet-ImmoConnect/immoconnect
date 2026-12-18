package ci.immoconnect.commun.dto;

import java.time.OffsetDateTime;

public record ParametreDto(String cle, String valeur, String description, OffsetDateTime modifieLe) { }
