package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutContrat;

public record LocataireDto(long id, String nom, String telephone, String email, boolean pieceExaminee, long logementId, String logement, String bien, Long contratId, StatutContrat contratStatut) { }
