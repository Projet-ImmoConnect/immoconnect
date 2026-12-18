package ci.immoconnect.commun.dto;

import ci.immoconnect.commun.enums.Operateur;
import ci.immoconnect.commun.enums.TypePaiement;

public record PaiementDemande(Long echeanceId, Long contratId, TypePaiement type, Operateur operateur, String numeroPayeur, String nomPayeur) { }
