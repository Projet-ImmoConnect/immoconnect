package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.enums.StatutCompte;
import java.time.OffsetDateTime;

public record UtilisateurAdminDto(long id, String telephone, String email, String nom, String prenom, Role role, StatutCompte statut, boolean pieceExaminee, OffsetDateTime inscritLe, OffsetDateTime derniereConnexion, int tentativesEchouees, OffsetDateTime verrouilleJusquA, long biens, long contrats) { }
