package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.StatutEcheance;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(schema = "immoconnect", name = "echeances")
public class Echeance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contrat_id", nullable = false, updatable = false)
    private Contrat contrat;

    @Column(name = "periode", nullable = false, length = 7, updatable = false)
    private String periode;

    @Column(name = "montant_fcfa", nullable = false, precision = 12, scale = 0, updatable = false)
    private BigDecimal montantFcfa;

    @Column(name = "date_limite", nullable = false, updatable = false)
    private LocalDate dateLimite;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20, updatable = false)
    private StatutEcheance statut = StatutEcheance.A_VENIR;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Contrat getContrat() { return contrat; }
    public void setContrat(Contrat v) { this.contrat = v; }
    public String getPeriode() { return periode; }
    public void setPeriode(String v) { this.periode = v; }
    public BigDecimal getMontantFcfa() { return montantFcfa; }
    public void setMontantFcfa(BigDecimal v) { this.montantFcfa = v; }
    public LocalDate getDateLimite() { return dateLimite; }
    public void setDateLimite(LocalDate v) { this.dateLimite = v; }
    public StatutEcheance getStatut() { return statut; }
    public void setStatut(StatutEcheance v) { this.statut = v; }
}
