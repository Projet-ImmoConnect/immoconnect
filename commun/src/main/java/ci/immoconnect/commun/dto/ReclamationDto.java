package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.CategorieReclamation;
import ci.immoconnect.commun.enums.StatutReclamation;
import java.time.OffsetDateTime;
import java.util.List;

public record ReclamationDto(long id, long logementId, String logement, String auteur, String proprietaire, CategorieReclamation categorie, String objet, String description, boolean urgente, StatutReclamation statut, OffsetDateTime creeeLe, OffsetDateTime miseAJourLe, List<PhotoDto> images, Long litigeId) { }
