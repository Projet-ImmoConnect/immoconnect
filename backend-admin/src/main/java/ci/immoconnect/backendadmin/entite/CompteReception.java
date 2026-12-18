package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.Operateur;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "comptes_reception")
public class CompteReception {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proprietaire_id", nullable = false, updatable = false)
    private Utilisateur proprietaire;

    @Enumerated(EnumType.STRING)
    @Column(name = "operateur", nullable = false, length = 20, updatable = false)
    private Operateur operateur;

    @Column(name = "numero", nullable = false, length = 20, updatable = false)
    private String numero;

    @Column(name = "titulaire", nullable = false, length = 160, updatable = false)
    private String titulaire;

    @Column(name = "actif", nullable = false, updatable = false)
    private Boolean actif;

    @Column(name = "enregistre_le", nullable = false, updatable = false)
    private OffsetDateTime enregistreLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Utilisateur getProprietaire() { return proprietaire; }
    public void setProprietaire(Utilisateur v) { this.proprietaire = v; }
    public Operateur getOperateur() { return operateur; }
    public void setOperateur(Operateur v) { this.operateur = v; }
    public String getNumero() { return numero; }
    public void setNumero(String v) { this.numero = v; }
    public String getTitulaire() { return titulaire; }
    public void setTitulaire(String v) { this.titulaire = v; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean v) { this.actif = v; }
    public OffsetDateTime getEnregistreLe() { return enregistreLe; }
    public void setEnregistreLe(OffsetDateTime v) { this.enregistreLe = v; }
}
