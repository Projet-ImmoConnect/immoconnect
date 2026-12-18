package ci.immoconnect.backendadmin.entite;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "journal_activite")
public class JournalActivite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_heure", nullable = false, updatable = false)
    private OffsetDateTime dateHeure = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", updatable = false)
    private Utilisateur utilisateur;

    @Column(name = "role", length = 20, updatable = false)
    private String role;

    @Column(name = "action", nullable = false, length = 50, updatable = false)
    private String action;

    @Column(name = "objet_type", length = 30, updatable = false)
    private String objetType;

    @Column(name = "objet_id", updatable = false)
    private Long objetId;

    @Column(name = "detail", length = 255, updatable = false)
    private String detail;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public OffsetDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(OffsetDateTime v) { this.dateHeure = v; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur v) { this.utilisateur = v; }
    public String getRole() { return role; }
    public void setRole(String v) { this.role = v; }
    public String getAction() { return action; }
    public void setAction(String v) { this.action = v; }
    public String getObjetType() { return objetType; }
    public void setObjetType(String v) { this.objetType = v; }
    public Long getObjetId() { return objetId; }
    public void setObjetId(Long v) { this.objetId = v; }
    public String getDetail() { return detail; }
    public void setDetail(String v) { this.detail = v; }
}
