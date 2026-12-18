package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.TypeBien;
import java.util.List;

public record BienSaisie(TypeBien type, String nom, String description, Integer nombreNiveaux, String commune, String quartier, String rueRepere, String precisions, List<LogementSaisie> logements, List<String> photos) { }
