package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.enums.StatutPiece;
import ci.immoconnect.commun.enums.TypePiece;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record PieceDto(long id, long utilisateurId, String utilisateur, Role role, String telephone, TypePiece type, String numero, LocalDate dateExpiration, StatutPiece statut, String motifRefus, OffsetDateTime deposeeLe, Long bienId, String bien, OffsetDateTime verifieeLe) { }
