package ci.immoconnect.backendadmin.entite;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "photos")
public class Photo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bien_id", nullable = false, updatable = false)
    private Bien bien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logement_id", updatable = false)
    private Logement logement;

    @Column(name = "chemin_fichier", nullable = false, length = 255, updatable = false)
    private String cheminFichier;

    @Column(name = "ordre", nullable = false, updatable = false)
    private Integer ordre;

    @Column(name = "ajoutee_le", nullable = false, updatable = false)
    private OffsetDateTime ajouteeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Bien getBien() { return bien; }
    public void setBien(Bien v) { this.bien = v; }
    public Logement getLogement() { return logement; }
    public void setLogement(Logement v) { this.logement = v; }
    public String getCheminFichier() { return cheminFichier; }
    public void setCheminFichier(String v) { this.cheminFichier = v; }
    public Integer getOrdre() { return ordre; }
    public void setOrdre(Integer v) { this.ordre = v; }
    public OffsetDateTime getAjouteeLe() { return ajouteeLe; }
    public void setAjouteeLe(OffsetDateTime v) { this.ajouteeLe = v; }
}
