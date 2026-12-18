package ci.immoconnect.backendadmin.entite;

import jakarta.persistence.*;

@Entity
@Table(schema = "immoconnect", name = "preferences")
public class Preferences {
    @Id
    private Long utilisateurId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @Column(name = "langue", nullable = false, length = 5, updatable = false)
    private String langue = "fr";

    @Column(name = "alerte_loyers", nullable = false, updatable = false)
    private Boolean alerteLoyers = Boolean.TRUE;

    @Column(name = "alerte_messages", nullable = false, updatable = false)
    private Boolean alerteMessages = Boolean.TRUE;

    @Column(name = "rappels_echeance", nullable = false, updatable = false)
    private Boolean rappelsEcheance = Boolean.TRUE;

    @Column(name = "alerte_demandes", nullable = false, updatable = false)
    private Boolean alerteDemandes = Boolean.TRUE;

    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long v) { this.utilisateurId = v; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur v) { this.utilisateur = v; }
    public String getLangue() { return langue; }
    public void setLangue(String v) { this.langue = v; }
    public Boolean getAlerteLoyers() { return alerteLoyers; }
    public void setAlerteLoyers(Boolean v) { this.alerteLoyers = v; }
    public Boolean getAlerteMessages() { return alerteMessages; }
    public void setAlerteMessages(Boolean v) { this.alerteMessages = v; }
    public Boolean getRappelsEcheance() { return rappelsEcheance; }
    public void setRappelsEcheance(Boolean v) { this.rappelsEcheance = v; }
    public Boolean getAlerteDemandes() { return alerteDemandes; }
    public void setAlerteDemandes(Boolean v) { this.alerteDemandes = v; }
}
