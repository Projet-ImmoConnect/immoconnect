package ci.immoconnect.commun.dto;

import java.math.BigDecimal;

public record Resume(long biens, long logements, long logementsOccupes, BigDecimal loyersEncaissesMois, long loyersEnRetard, long contratsActifs, long notificationsNonLues) { }
