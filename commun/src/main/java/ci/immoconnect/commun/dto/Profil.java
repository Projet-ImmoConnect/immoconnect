package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.enums.StatutCompte;

public record Profil(long id, String telephone, String email, String nom, String prenom, Role role, StatutCompte statut, boolean pieceExaminee) { }
