package ci.immoconnect.backendadmin.entite;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false, updatable = false)
    private Utilisateur utilisateur;

    @Column(name = "type", nullable = false, length = 40, updatable = false)
    private String type;

    @Column(name = "texte", nullable = false, length = 255, updatable = false)
    private String texte;

    @Column(name = "objet_type", length = 30, updatable = false)
    private String objetType;

    @Column(name = "objet_id", updatable = false)
    private Long objetId;

    @Column(name = "lue", nullable = false, updatable = false)
    private Boolean lue = Boolean.FALSE;

    @Column(name = "creee_le", nullable = false, updatable = false)
    private OffsetDateTime creeeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur v) { this.utilisateur = v; }
    public String getType() { return type; }
    public void setType(String v) { this.type = v; }
    public String getTexte() { return texte; }
    public void setTexte(String v) { this.texte = v; }
    public String getObjetType() { return objetType; }
    public void setObjetType(String v) { this.objetType = v; }
    public Long getObjetId() { return objetId; }
    public void setObjetId(Long v) { this.objetId = v; }
    public Boolean getLue() { return lue; }
    public void setLue(Boolean v) { this.lue = v; }
    public OffsetDateTime getCreeeLe() { return creeeLe; }
    public void setCreeeLe(OffsetDateTime v) { this.creeeLe = v; }
}
