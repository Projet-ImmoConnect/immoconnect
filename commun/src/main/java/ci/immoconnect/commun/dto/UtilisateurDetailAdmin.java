package ci.immoconnect.commun.dto;

import java.util.List;

public record UtilisateurDetailAdmin(UtilisateurAdminDto utilisateur, List<PieceDto> pieces, List<LigneJournal> activite, List<BienResume> biens, List<ContratDto> contrats) { }
