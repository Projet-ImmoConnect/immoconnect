package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.CategorieReclamation;
import ci.immoconnect.commun.enums.StatutReclamation;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "reclamations")
public class Reclamation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "logement_id", nullable = false, updatable = false)
    private Logement logement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false, updatable = false)
    private Utilisateur auteur;

    @Enumerated(EnumType.STRING)
    @Column(name = "categorie", nullable = false, length = 30, updatable = false)
    private CategorieReclamation categorie;

    @Column(name = "objet", nullable = false, length = 120, updatable = false)
    private String objet;

    @Column(name = "description", nullable = false, updatable = false)
    private String description;

    @Column(name = "urgente", nullable = false, updatable = false)
    private Boolean urgente = Boolean.FALSE;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20, updatable = false)
    private StatutReclamation statut = StatutReclamation.ENVOYEE;

    @Column(name = "creee_le", nullable = false, updatable = false)
    private OffsetDateTime creeeLe = OffsetDateTime.now();

    @Column(name = "mise_a_jour_le", nullable = false, updatable = false)
    private OffsetDateTime miseAJourLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Logement getLogement() { return logement; }
    public void setLogement(Logement v) { this.logement = v; }
    public Utilisateur getAuteur() { return auteur; }
    public void setAuteur(Utilisateur v) { this.auteur = v; }
    public CategorieReclamation getCategorie() { return categorie; }
    public void setCategorie(CategorieReclamation v) { this.categorie = v; }
    public String getObjet() { return objet; }
    public void setObjet(String v) { this.objet = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }
    public Boolean getUrgente() { return urgente; }
    public void setUrgente(Boolean v) { this.urgente = v; }
    public StatutReclamation getStatut() { return statut; }
    public void setStatut(StatutReclamation v) { this.statut = v; }
    public OffsetDateTime getCreeeLe() { return creeeLe; }
    public void setCreeeLe(OffsetDateTime v) { this.creeeLe = v; }
    public OffsetDateTime getMiseAJourLe() { return miseAJourLe; }
    public void setMiseAJourLe(OffsetDateTime v) { this.miseAJourLe = v; }
}
