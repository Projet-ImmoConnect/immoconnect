package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutDemande;
import java.time.OffsetDateTime;
import java.util.List;

public record DemandeScDto(long id, String numero, String sujet, StatutDemande statut, OffsetDateTime creeeLe, OffsetDateTime closeLe, String utilisateur, String telephone, List<MessageDto> messages) { }
