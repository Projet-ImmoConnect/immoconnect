package ci.immoconnect.backend.entite;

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
    @JoinColumn(name = "proprietaire_id", nullable = false)
    private Utilisateur proprietaire;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private TypeBien type;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "description")
    private String description;

    @Column(name = "nombre_niveaux")
    private Integer nombreNiveaux;

    @Column(name = "commune", nullable = false, length = 60)
    private String commune;

    @Column(name = "quartier", length = 80)
    private String quartier;

    @Column(name = "rue_repere", length = 150)
    private String rueRepere;

    @Column(name = "precisions", length = 255)
    private String precisions;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutBien statut = StatutBien.BROUILLON;

    @Column(name = "propriete_examinee", nullable = false, updatable = false)
    private Boolean proprieteExaminee = Boolean.FALSE;

    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    @Column(name = "publie_le")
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
