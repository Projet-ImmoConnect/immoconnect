package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.StatutLogement;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(schema = "immoconnect", name = "logements")
public class Logement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bien_id", nullable = false, updatable = false)
    private Bien bien;

    @Column(name = "nom", nullable = false, length = 50, updatable = false)
    private String nom;

    @Column(name = "etage", length = 20, updatable = false)
    private String etage;

    @Column(name = "nombre_pieces", updatable = false)
    private Integer nombrePieces;

    @Column(name = "surface_m2", updatable = false)
    private BigDecimal surfaceM2;

    @Column(name = "meuble", nullable = false, updatable = false)
    private Boolean meuble = Boolean.FALSE;

    @Column(name = "loyer_fcfa", nullable = false, precision = 12, scale = 0, updatable = false)
    private BigDecimal loyerFcfa;

    @Column(name = "charges_fcfa", nullable = false, precision = 12, scale = 0, updatable = false)
    private BigDecimal chargesFcfa = new BigDecimal("0");

    @Column(name = "caution_mois", nullable = false, updatable = false)
    private Integer cautionMois;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20, updatable = false)
    private StatutLogement statut = StatutLogement.LIBRE;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Bien getBien() { return bien; }
    public void setBien(Bien v) { this.bien = v; }
    public String getNom() { return nom; }
    public void setNom(String v) { this.nom = v; }
    public String getEtage() { return etage; }
    public void setEtage(String v) { this.etage = v; }
    public Integer getNombrePieces() { return nombrePieces; }
    public void setNombrePieces(Integer v) { this.nombrePieces = v; }
    public BigDecimal getSurfaceM2() { return surfaceM2; }
    public void setSurfaceM2(BigDecimal v) { this.surfaceM2 = v; }
    public Boolean getMeuble() { return meuble; }
    public void setMeuble(Boolean v) { this.meuble = v; }
    public BigDecimal getLoyerFcfa() { return loyerFcfa; }
    public void setLoyerFcfa(BigDecimal v) { this.loyerFcfa = v; }
    public BigDecimal getChargesFcfa() { return chargesFcfa; }
    public void setChargesFcfa(BigDecimal v) { this.chargesFcfa = v; }
    public Integer getCautionMois() { return cautionMois; }
    public void setCautionMois(Integer v) { this.cautionMois = v; }
    public StatutLogement getStatut() { return statut; }
    public void setStatut(StatutLogement v) { this.statut = v; }
}
