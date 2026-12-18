package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.Operateur;
import java.time.OffsetDateTime;

public record CompteReceptionDto(Long id, Operateur operateur, String numero, String titulaire, boolean actif, OffsetDateTime enregistreLe) { }
