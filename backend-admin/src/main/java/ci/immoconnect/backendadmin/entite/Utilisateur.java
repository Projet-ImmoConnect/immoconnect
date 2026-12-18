package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.Role;
import ci.immoconnect.commun.enums.StatutCompte;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "utilisateurs")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "telephone", nullable = false, length = 20, updatable = false)
    private String telephone;

    @Column(name = "email", length = 150, updatable = false)
    private String email;

    @Column(name = "mot_de_passe_hache", nullable = false, length = 100, updatable = false)
    private String motDePasseHache;

    @Column(name = "nom", nullable = false, length = 80, updatable = false)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 80, updatable = false)
    private String prenom;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20, updatable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutCompte statut = StatutCompte.CREE;

    @Column(name = "piece_examinee", nullable = false)
    private Boolean pieceExaminee = Boolean.FALSE;

    @Column(name = "inscrit_le", nullable = false, updatable = false)
    private OffsetDateTime inscritLe = OffsetDateTime.now();

    @Column(name = "derniere_connexion", updatable = false)
    private OffsetDateTime derniereConnexion;

    @Column(name = "tentatives_echouees", nullable = false)
    private Integer tentativesEchouees = Integer.valueOf(0);

    @Column(name = "verrouille_jusqu_a")
    private OffsetDateTime verrouilleJusquA;

    @Column(name = "supprime_le", updatable = false)
    private OffsetDateTime supprimeLe;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String v) { this.telephone = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public String getMotDePasseHache() { return motDePasseHache; }
    public void setMotDePasseHache(String v) { this.motDePasseHache = v; }
    public String getNom() { return nom; }
    public void setNom(String v) { this.nom = v; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String v) { this.prenom = v; }
    public Role getRole() { return role; }
    public void setRole(Role v) { this.role = v; }
    public StatutCompte getStatut() { return statut; }
    public void setStatut(StatutCompte v) { this.statut = v; }
    public Boolean getPieceExaminee() { return pieceExaminee; }
    public void setPieceExaminee(Boolean v) { this.pieceExaminee = v; }
    public OffsetDateTime getInscritLe() { return inscritLe; }
    public void setInscritLe(OffsetDateTime v) { this.inscritLe = v; }
    public OffsetDateTime getDerniereConnexion() { return derniereConnexion; }
    public void setDerniereConnexion(OffsetDateTime v) { this.derniereConnexion = v; }
    public Integer getTentativesEchouees() { return tentativesEchouees; }
    public void setTentativesEchouees(Integer v) { this.tentativesEchouees = v; }
    public OffsetDateTime getVerrouilleJusquA() { return verrouilleJusquA; }
    public void setVerrouilleJusquA(OffsetDateTime v) { this.verrouilleJusquA = v; }
    public OffsetDateTime getSupprimeLe() { return supprimeLe; }
    public void setSupprimeLe(OffsetDateTime v) { this.supprimeLe = v; }
}
