package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.Operateur;

public record SouscriptionDemande(long planId, Operateur operateur, String numeroPayeur) { }
