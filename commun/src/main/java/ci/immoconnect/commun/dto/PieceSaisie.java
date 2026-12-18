package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.TypePiece;
import java.time.LocalDate;

public record PieceSaisie(TypePiece type, String numero, LocalDate dateExpiration, Long bienId, String nomFichier, String donnees) { }
