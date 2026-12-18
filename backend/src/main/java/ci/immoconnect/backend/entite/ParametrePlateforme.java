package ci.immoconnect.backend.entite;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "parametres_plateforme")
public class ParametrePlateforme {
    @Id
    @Column(name = "cle", nullable = false, length = 50, updatable = false)
    private String cle;

    @Column(name = "valeur", nullable = false, length = 255, updatable = false)
    private String valeur;

    @Column(name = "description", length = 255, updatable = false)
    private String description;

    @Column(name = "modifie_le", nullable = false, updatable = false)
    private OffsetDateTime modifieLe = OffsetDateTime.now();

    public String getCle() { return cle; }
    public void setCle(String v) { this.cle = v; }
    public String getValeur() { return valeur; }
    public void setValeur(String v) { this.valeur = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }
    public OffsetDateTime getModifieLe() { return modifieLe; }
    public void setModifieLe(OffsetDateTime v) { this.modifieLe = v; }
}
