package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutAdministrateur;
import java.time.OffsetDateTime;

public record MembreEquipe(long id, String telephone, String nom, String prenom, StatutAdministrateur statut,
                           boolean motDePasseProvisoire, OffsetDateTime derniereConnexion, String creePar, boolean moi) { }
