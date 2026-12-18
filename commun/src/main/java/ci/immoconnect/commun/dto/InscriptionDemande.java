package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.Role;

public record InscriptionDemande(String telephone, String email, String nom, String prenom, Role role, String motDePasse) { }
