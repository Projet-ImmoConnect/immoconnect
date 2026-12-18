package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutBien;
import ci.immoconnect.commun.enums.TypeBien;
import java.time.OffsetDateTime;
import java.util.List;

public record BienDetail(long id, TypeBien type, String nom, String description, Integer nombreNiveaux, String commune, String quartier, String rueRepere, String precisions, StatutBien statut, boolean proprieteExaminee, OffsetDateTime publieLe, List<LogementDto> logements, List<PhotoDto> photos) { }
