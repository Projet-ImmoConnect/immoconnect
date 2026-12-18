package ci.immoconnect.backend.entite;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(schema = "immoconnect", name = "plans_abonnement")
public class PlanAbonnement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom", nullable = false, length = 40, updatable = false)
    private String nom;

    @Column(name = "biens_max", updatable = false)
    private Integer biensMax;

    @Column(name = "prix_mensuel_fcfa", nullable = false, precision = 12, scale = 0, updatable = false)
    private BigDecimal prixMensuelFcfa;

    @Column(name = "duree_mois", nullable = false, updatable = false)
    private Integer dureeMois = Integer.valueOf(1);

    @Column(name = "actif", nullable = false, updatable = false)
    private Boolean actif = Boolean.TRUE;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public String getNom() { return nom; }
    public void setNom(String v) { this.nom = v; }
    public Integer getBiensMax() { return biensMax; }
    public void setBiensMax(Integer v) { this.biensMax = v; }
    public BigDecimal getPrixMensuelFcfa() { return prixMensuelFcfa; }
    public void setPrixMensuelFcfa(BigDecimal v) { this.prixMensuelFcfa = v; }
    public Integer getDureeMois() { return dureeMois; }
    public void setDureeMois(Integer v) { this.dureeMois = v; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean v) { this.actif = v; }
}
