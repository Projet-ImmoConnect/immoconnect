package ci.immoconnect.backend.entite;

import ci.immoconnect.commun.enums.ObjectifOtp;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "codes_otp")
public class CodeOtp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Enumerated(EnumType.STRING)
    @Column(name = "objectif", nullable = false, length = 20)
    private ObjectifOtp objectif;

    @Column(name = "code_hache", nullable = false, length = 100)
    private String codeHache;

    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    @Column(name = "expire_le", nullable = false)
    private OffsetDateTime expireLe;

    @Column(name = "essais", nullable = false)
    private Integer essais = Integer.valueOf(0);

    @Column(name = "utilise", nullable = false)
    private Boolean utilise = Boolean.FALSE;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur v) { this.utilisateur = v; }
    public ObjectifOtp getObjectif() { return objectif; }
    public void setObjectif(ObjectifOtp v) { this.objectif = v; }
    public String getCodeHache() { return codeHache; }
    public void setCodeHache(String v) { this.codeHache = v; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime v) { this.creeLe = v; }
    public OffsetDateTime getExpireLe() { return expireLe; }
    public void setExpireLe(OffsetDateTime v) { this.expireLe = v; }
    public Integer getEssais() { return essais; }
    public void setEssais(Integer v) { this.essais = v; }
    public Boolean getUtilise() { return utilise; }
    public void setUtilise(Boolean v) { this.utilise = v; }
}
