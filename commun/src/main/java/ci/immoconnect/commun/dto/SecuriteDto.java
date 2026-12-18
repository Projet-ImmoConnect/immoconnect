package ci.immoconnect.commun.dto;

import java.util.List;

public record SecuriteDto(List<UtilisateurAdminDto> comptesVerrouilles, List<LigneJournal> connexionsEchouees, List<LigneJournal> journalAdministration) { }
