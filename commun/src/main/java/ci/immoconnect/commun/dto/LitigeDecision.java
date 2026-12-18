package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutLitige;

public record LitigeDecision(StatutLitige statut, String notes) { }
