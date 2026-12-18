package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.StatutBien;
import ci.immoconnect.commun.enums.TypeBien;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "biens")
public class Bien {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proprietaire_id", nullable = false, updatable = false)
    private Utilisateur proprietaire;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30, updatable = false)
    private TypeBien type;

    @Column(name = "nom", nullable = false, length = 100, updatable = false)
    private String nom;

    @Column(name = "description", updatable = false)
    private String description;

    @Column(name = "nombre_niveaux", updatable = false)
    private Integer nombreNiveaux;

    @Column(name = "commune", nullable = false, length = 60, updatable = false)
    private String commune;

    @Column(name = "quartier", length = 80, updatable = false)
    private String quartier;

    @Column(name = "rue_repere", length = 150, updatable = false)
    private String rueRepere;

    @Column(name = "precisions", length = 255, updatable = false)
    private String precisions;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20, updatable = false)
    private StatutBien statut = StatutBien.BROUILLON;

    @Column(name = "propriete_examinee", nullable = false)
    private Boolean proprieteExaminee = Boolean.FALSE;

    @Column(name = "cree_le", nullable = false, updatable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    @Column(name = "publie_le", updatable = false)
    private OffsetDateTime publieLe;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Utilisateur getProprietaire() { return proprietaire; }
    public void setProprietaire(Utilisateur v) { this.proprietaire = v; }
    public TypeBien getType() { return type; }
    public void setType(TypeBien v) { this.type = v; }
    public String getNom() { return nom; }
    public void setNom(String v) { this.nom = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }
    public Integer getNombreNiveaux() { return nombreNiveaux; }
    public void setNombreNiveaux(Integer v) { this.nombreNiveaux = v; }
    public String getCommune() { return commune; }
    public void setCommune(String v) { this.commune = v; }
    public String getQuartier() { return quartier; }
    public void setQuartier(String v) { this.quartier = v; }
    public String getRueRepere() { return rueRepere; }
    public void setRueRepere(String v) { this.rueRepere = v; }
    public String getPrecisions() { return precisions; }
    public void setPrecisions(String v) { this.precisions = v; }
    public StatutBien getStatut() { return statut; }
    public void setStatut(StatutBien v) { this.statut = v; }
    public Boolean getProprieteExaminee() { return proprieteExaminee; }
    public void setProprieteExaminee(Boolean v) { this.proprieteExaminee = v; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime v) { this.creeLe = v; }
    public OffsetDateTime getPublieLe() { return publieLe; }
    public void setPublieLe(OffsetDateTime v) { this.publieLe = v; }
}
