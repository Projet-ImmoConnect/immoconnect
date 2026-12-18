package ci.immoconnect.backendadmin.entite;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "messages_litige")
public class MessageLitige {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "litige_id", nullable = false, updatable = false)
    private Litige litige;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id", updatable = false)
    private Utilisateur auteur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrateur_id", updatable = false)
    private Administrateur administrateur;

    @Column(name = "contenu", nullable = false, updatable = false)
    private String contenu;

    @Column(name = "envoye_le", nullable = false, updatable = false)
    private OffsetDateTime envoyeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Litige getLitige() { return litige; }
    public void setLitige(Litige v) { this.litige = v; }
    public Utilisateur getAuteur() { return auteur; }
    public void setAuteur(Utilisateur v) { this.auteur = v; }
    public Administrateur getAdministrateur() { return administrateur; }
    public void setAdministrateur(Administrateur v) { this.administrateur = v; }
    public String getContenu() { return contenu; }
    public void setContenu(String v) { this.contenu = v; }
    public OffsetDateTime getEnvoyeLe() { return envoyeLe; }
    public void setEnvoyeLe(OffsetDateTime v) { this.envoyeLe = v; }
}
