package ci.immoconnect.backend.entite;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "messages_service_client")
public class MessageServiceClient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id", nullable = false)
    private DemandeServiceClient demande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    @Column(name = "administrateur_id")
    private Long administrateurId;

    @Column(name = "contenu", nullable = false)
    private String contenu;

    @Column(name = "envoye_le", nullable = false)
    private OffsetDateTime envoyeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public DemandeServiceClient getDemande() { return demande; }
    public void setDemande(DemandeServiceClient v) { this.demande = v; }
    public Utilisateur getAuteur() { return auteur; }
    public void setAuteur(Utilisateur v) { this.auteur = v; }
    public Long getAdministrateurId() { return administrateurId; }
    public void setAdministrateurId(Long v) { this.administrateurId = v; }
    public String getContenu() { return contenu; }
    public void setContenu(String v) { this.contenu = v; }
    public OffsetDateTime getEnvoyeLe() { return envoyeLe; }
    public void setEnvoyeLe(OffsetDateTime v) { this.envoyeLe = v; }
}
