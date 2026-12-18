package ci.immoconnect.backendadmin.entite;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "conversations")
public class Conversation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "logement_id", nullable = false, updatable = false)
    private Logement logement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proprietaire_id", nullable = false, updatable = false)
    private Utilisateur proprietaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "locataire_id", nullable = false, updatable = false)
    private Utilisateur locataire;

    @Column(name = "creee_le", nullable = false, updatable = false)
    private OffsetDateTime creeeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Logement getLogement() { return logement; }
    public void setLogement(Logement v) { this.logement = v; }
    public Utilisateur getProprietaire() { return proprietaire; }
    public void setProprietaire(Utilisateur v) { this.proprietaire = v; }
    public Utilisateur getLocataire() { return locataire; }
    public void setLocataire(Utilisateur v) { this.locataire = v; }
    public OffsetDateTime getCreeeLe() { return creeeLe; }
    public void setCreeeLe(OffsetDateTime v) { this.creeeLe = v; }
}
