package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.StatutAbonnement;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "abonnements")
public class Abonnement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proprietaire_id", nullable = false, updatable = false)
    private Utilisateur proprietaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false, updatable = false)
    private PlanAbonnement plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutAbonnement statut = StatutAbonnement.ACTIF;

    @Column(name = "debut", nullable = false, updatable = false)
    private LocalDate debut;

    @Column(name = "fin", updatable = false)
    private LocalDate fin;

    @Column(name = "reference_paiement", length = 20, updatable = false)
    private String referencePaiement;

    @Column(name = "cree_le", nullable = false, updatable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Utilisateur getProprietaire() { return proprietaire; }
    public void setProprietaire(Utilisateur v) { this.proprietaire = v; }
    public PlanAbonnement getPlan() { return plan; }
    public void setPlan(PlanAbonnement v) { this.plan = v; }
    public StatutAbonnement getStatut() { return statut; }
    public void setStatut(StatutAbonnement v) { this.statut = v; }
    public LocalDate getDebut() { return debut; }
    public void setDebut(LocalDate v) { this.debut = v; }
    public LocalDate getFin() { return fin; }
    public void setFin(LocalDate v) { this.fin = v; }
    public String getReferencePaiement() { return referencePaiement; }
    public void setReferencePaiement(String v) { this.referencePaiement = v; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime v) { this.creeLe = v; }
}
