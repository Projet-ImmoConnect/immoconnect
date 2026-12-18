package ci.immoconnect.commun.dto;

import java.util.List;

public record TableauDeBord(long utilisateurs, long proprietaires, long locataires, long piecesAVerifier,
                            long litigesOuverts, long abonnementsActifs, long demandesServiceClient,
                            List<LigneJournal> activiteRecente) { }
