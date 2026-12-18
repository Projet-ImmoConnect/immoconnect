package ci.immoconnect.commun.dto;

import java.time.OffsetDateTime;

public record LigneJournal(long id, OffsetDateTime dateHeure, String utilisateur, String role, String action,
                           String objetType, Long objetId, String detail) { }
