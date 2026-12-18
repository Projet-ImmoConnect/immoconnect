package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.StatutContrat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record ContratDto(long id, String numero, long logementId, String logement, String bien, String adresse, long locataireId, String locataire, String locataireTelephone, String proprietaire, String proprietaireTelephone, LocalDate debut, int dureeMois, BigDecimal loyerFcfa, BigDecimal chargesFcfa, int jourEcheance, BigDecimal cautionFcfa, StatutContrat statut, OffsetDateTime proposeLe, OffsetDateTime accepteLe, boolean cautionPayee) { }
