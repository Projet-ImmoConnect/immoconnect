package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.StatutDemande;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "demandes_service_client")
public class DemandeServiceClient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, length = 12, updatable = false)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false, updatable = false)
    private Utilisateur utilisateur;

    @Column(name = "sujet", nullable = false, length = 120, updatable = false)
    private String sujet;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutDemande statut = StatutDemande.EN_ATTENTE;

    @Column(name = "creee_le", nullable = false, updatable = false)
    private OffsetDateTime creeeLe = OffsetDateTime.now();

    @Column(name = "close_le")
    private OffsetDateTime closeLe;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public String getNumero() { return numero; }
    public void setNumero(String v) { this.numero = v; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur v) { this.utilisateur = v; }
    public String getSujet() { return sujet; }
    public void setSujet(String v) { this.sujet = v; }
    public StatutDemande getStatut() { return statut; }
    public void setStatut(StatutDemande v) { this.statut = v; }
    public OffsetDateTime getCreeeLe() { return creeeLe; }
    public void setCreeeLe(OffsetDateTime v) { this.creeeLe = v; }
    public OffsetDateTime getCloseLe() { return closeLe; }
    public void setCloseLe(OffsetDateTime v) { this.closeLe = v; }
}
