package ci.immoconnect.backendadmin.entite;

import jakarta.persistence.*;

@Entity
@Table(schema = "immoconnect", name = "reclamation_images")
public class ImageReclamation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reclamation_id", nullable = false, updatable = false)
    private Reclamation reclamation;

    @Column(name = "chemin_fichier", nullable = false, length = 255, updatable = false)
    private String cheminFichier;

    @Column(name = "ordre", nullable = false, updatable = false)
    private Integer ordre;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Reclamation getReclamation() { return reclamation; }
    public void setReclamation(Reclamation v) { this.reclamation = v; }
    public String getCheminFichier() { return cheminFichier; }
    public void setCheminFichier(String v) { this.cheminFichier = v; }
    public Integer getOrdre() { return ordre; }
    public void setOrdre(Integer v) { this.ordre = v; }
}
