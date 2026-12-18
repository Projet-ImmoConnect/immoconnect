package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutBien;
import ci.immoconnect.commun.enums.TypeBien;
import java.time.OffsetDateTime;

public record BienResume(long id, TypeBien type, String nom, String commune, String quartier, StatutBien statut, long logements, long occupes, OffsetDateTime publieLe, String proprietaire, boolean proprieteExaminee) { }
