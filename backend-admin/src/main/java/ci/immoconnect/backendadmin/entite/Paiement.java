package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.Operateur;
import ci.immoconnect.commun.enums.StatutPaiement;
import ci.immoconnect.commun.enums.TypePaiement;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "paiements")
public class Paiement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference", nullable = false, length = 20, updatable = false)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contrat_id", nullable = false, updatable = false)
    private Contrat contrat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "echeance_id", updatable = false)
    private Echeance echeance;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10, updatable = false)
    private TypePaiement type;

    @Column(name = "montant_fcfa", nullable = false, precision = 12, scale = 0, updatable = false)
    private BigDecimal montantFcfa;

    @Enumerated(EnumType.STRING)
    @Column(name = "operateur", nullable = false, length = 20, updatable = false)
    private Operateur operateur;

    @Column(name = "numero_payeur", nullable = false, length = 20, updatable = false)
    private String numeroPayeur;

    @Column(name = "nom_payeur", nullable = false, length = 160, updatable = false)
    private String nomPayeur;

    @Column(name = "reference_operateur", length = 40, updatable = false)
    private String referenceOperateur;

    @Column(name = "simule", nullable = false, updatable = false)
    private Boolean simule = Boolean.TRUE;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20, updatable = false)
    private StatutPaiement statut = StatutPaiement.INITIE;

    @Column(name = "initie_le", nullable = false, updatable = false)
    private OffsetDateTime initieLe = OffsetDateTime.now();

    @Column(name = "valide_le", updatable = false)
    private OffsetDateTime valideLe;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { this.reference = v; }
    public Contrat getContrat() { return contrat; }
    public void setContrat(Contrat v) { this.contrat = v; }
    public Echeance getEcheance() { return echeance; }
    public void setEcheance(Echeance v) { this.echeance = v; }
    public TypePaiement getType() { return type; }
    public void setType(TypePaiement v) { this.type = v; }
    public BigDecimal getMontantFcfa() { return montantFcfa; }
    public void setMontantFcfa(BigDecimal v) { this.montantFcfa = v; }
    public Operateur getOperateur() { return operateur; }
    public void setOperateur(Operateur v) { this.operateur = v; }
    public String getNumeroPayeur() { return numeroPayeur; }
    public void setNumeroPayeur(String v) { this.numeroPayeur = v; }
    public String getNomPayeur() { return nomPayeur; }
    public void setNomPayeur(String v) { this.nomPayeur = v; }
    public String getReferenceOperateur() { return referenceOperateur; }
    public void setReferenceOperateur(String v) { this.referenceOperateur = v; }
    public Boolean getSimule() { return simule; }
    public void setSimule(Boolean v) { this.simule = v; }
    public StatutPaiement getStatut() { return statut; }
    public void setStatut(StatutPaiement v) { this.statut = v; }
    public OffsetDateTime getInitieLe() { return initieLe; }
    public void setInitieLe(OffsetDateTime v) { this.initieLe = v; }
    public OffsetDateTime getValideLe() { return valideLe; }
    public void setValideLe(OffsetDateTime v) { this.valideLe = v; }
}
