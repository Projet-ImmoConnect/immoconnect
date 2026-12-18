package ci.immoconnect.backend.entite;

import ci.immoconnect.commun.enums.StatutLitige;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "litiges")
public class Litige {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference", nullable = false, length = 12, updatable = false)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reclamation_id", updatable = false)
    private Reclamation reclamation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "logement_id", nullable = false, updatable = false)
    private Logement logement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ouvert_par", nullable = false, updatable = false)
    private Utilisateur ouvertPar;

    @Column(name = "motif", nullable = false, length = 160, updatable = false)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutLitige statut = StatutLitige.OUVERT;

    @Column(name = "notes", updatable = false)
    private String notes;

    @Column(name = "ouvert_le", nullable = false, updatable = false)
    private OffsetDateTime ouvertLe = OffsetDateTime.now();

    @Column(name = "clos_le")
    private OffsetDateTime closLe;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { this.reference = v; }
    public Reclamation getReclamation() { return reclamation; }
    public void setReclamation(Reclamation v) { this.reclamation = v; }
    public Logement getLogement() { return logement; }
    public void setLogement(Logement v) { this.logement = v; }
    public Utilisateur getOuvertPar() { return ouvertPar; }
    public void setOuvertPar(Utilisateur v) { this.ouvertPar = v; }
    public String getMotif() { return motif; }
    public void setMotif(String v) { this.motif = v; }
    public StatutLitige getStatut() { return statut; }
    public void setStatut(StatutLitige v) { this.statut = v; }
    public String getNotes() { return notes; }
    public void setNotes(String v) { this.notes = v; }
    public OffsetDateTime getOuvertLe() { return ouvertLe; }
    public void setOuvertLe(OffsetDateTime v) { this.ouvertLe = v; }
    public OffsetDateTime getClosLe() { return closLe; }
    public void setClosLe(OffsetDateTime v) { this.closLe = v; }
}
