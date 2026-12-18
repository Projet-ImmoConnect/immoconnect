package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.StatutCode;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "codes_invitation")
public class CodeInvitation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, length = 11, updatable = false)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "logement_id", nullable = false, updatable = false)
    private Logement logement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cree_par", nullable = false, updatable = false)
    private Utilisateur creePar;

    @Column(name = "destinataire_prevu", length = 120, updatable = false)
    private String destinatairePrevu;

    @Column(name = "cree_le", nullable = false, updatable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    @Column(name = "expire_le", nullable = false, updatable = false)
    private OffsetDateTime expireLe;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20, updatable = false)
    private StatutCode statut = StatutCode.CREE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilise_par", updatable = false)
    private Utilisateur utilisePar;

    @Column(name = "utilise_le", updatable = false)
    private OffsetDateTime utiliseLe;

    @Column(name = "confirme_le", updatable = false)
    private OffsetDateTime confirmeLe;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public String getCode() { return code; }
    public void setCode(String v) { this.code = v; }
    public Logement getLogement() { return logement; }
    public void setLogement(Logement v) { this.logement = v; }
    public Utilisateur getCreePar() { return creePar; }
    public void setCreePar(Utilisateur v) { this.creePar = v; }
    public String getDestinatairePrevu() { return destinatairePrevu; }
    public void setDestinatairePrevu(String v) { this.destinatairePrevu = v; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime v) { this.creeLe = v; }
    public OffsetDateTime getExpireLe() { return expireLe; }
    public void setExpireLe(OffsetDateTime v) { this.expireLe = v; }
    public StatutCode getStatut() { return statut; }
    public void setStatut(StatutCode v) { this.statut = v; }
    public Utilisateur getUtilisePar() { return utilisePar; }
    public void setUtilisePar(Utilisateur v) { this.utilisePar = v; }
    public OffsetDateTime getUtiliseLe() { return utiliseLe; }
    public void setUtiliseLe(OffsetDateTime v) { this.utiliseLe = v; }
    public OffsetDateTime getConfirmeLe() { return confirmeLe; }
    public void setConfirmeLe(OffsetDateTime v) { this.confirmeLe = v; }
}
