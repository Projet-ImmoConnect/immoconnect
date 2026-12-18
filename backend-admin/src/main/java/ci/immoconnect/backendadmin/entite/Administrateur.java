package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.StatutAdministrateur;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "administration", name = "administrateurs")
public class Administrateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "telephone", nullable = false, length = 20)
    private String telephone;

    @Column(name = "nom", nullable = false, length = 80)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 80)
    private String prenom;

    @Column(name = "mot_de_passe_hache", nullable = false, length = 100)
    private String motDePasseHache;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutAdministrateur statut = StatutAdministrateur.ACTIF;

    @Column(name = "doit_changer_mot_de_passe", nullable = false)
    private Boolean doitChangerMotDePasse = Boolean.TRUE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cree_par")
    private Administrateur creePar;

    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    @Column(name = "derniere_connexion")
    private OffsetDateTime derniereConnexion;

    @Column(name = "tentatives_echouees", nullable = false)
    private Integer tentativesEchouees = Integer.valueOf(0);

    @Column(name = "verrouille_jusqu_a")
    private OffsetDateTime verrouilleJusquA;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String v) { this.telephone = v; }
    public String getNom() { return nom; }
    public void setNom(String v) { this.nom = v; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String v) { this.prenom = v; }
    public String getMotDePasseHache() { return motDePasseHache; }
    public void setMotDePasseHache(String v) { this.motDePasseHache = v; }
    public StatutAdministrateur getStatut() { return statut; }
    public void setStatut(StatutAdministrateur v) { this.statut = v; }
    public Boolean getDoitChangerMotDePasse() { return doitChangerMotDePasse; }
    public void setDoitChangerMotDePasse(Boolean v) { this.doitChangerMotDePasse = v; }
    public Administrateur getCreePar() { return creePar; }
    public void setCreePar(Administrateur v) { this.creePar = v; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime v) { this.creeLe = v; }
    public OffsetDateTime getDerniereConnexion() { return derniereConnexion; }
    public void setDerniereConnexion(OffsetDateTime v) { this.derniereConnexion = v; }
    public Integer getTentativesEchouees() { return tentativesEchouees; }
    public void setTentativesEchouees(Integer v) { this.tentativesEchouees = v; }
    public OffsetDateTime getVerrouilleJusquA() { return verrouilleJusquA; }
    public void setVerrouilleJusquA(OffsetDateTime v) { this.verrouilleJusquA = v; }
}
