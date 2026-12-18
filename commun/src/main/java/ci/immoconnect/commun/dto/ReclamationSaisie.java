package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.CategorieReclamation;
import java.util.List;

public record ReclamationSaisie(long logementId, CategorieReclamation categorie, String objet, String description, boolean urgente, List<String> images) { }
