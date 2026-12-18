package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.TypeRecu;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "recus")
public class Recu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paiement_id", nullable = false, updatable = false)
    private Paiement paiement;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20, updatable = false)
    private TypeRecu type;

    @Column(name = "numero", nullable = false, length = 20, updatable = false)
    private String numero;

    @Column(name = "code_verification", nullable = false, length = 20, updatable = false)
    private String codeVerification;

    @Column(name = "chemin_pdf", nullable = false, length = 255, updatable = false)
    private String cheminPdf;

    @Column(name = "genere_le", nullable = false, updatable = false)
    private OffsetDateTime genereLe = OffsetDateTime.now();

    @Column(name = "telechargements", nullable = false, updatable = false)
    private Integer telechargements = Integer.valueOf(0);

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Paiement getPaiement() { return paiement; }
    public void setPaiement(Paiement v) { this.paiement = v; }
    public TypeRecu getType() { return type; }
    public void setType(TypeRecu v) { this.type = v; }
    public String getNumero() { return numero; }
    public void setNumero(String v) { this.numero = v; }
    public String getCodeVerification() { return codeVerification; }
    public void setCodeVerification(String v) { this.codeVerification = v; }
    public String getCheminPdf() { return cheminPdf; }
    public void setCheminPdf(String v) { this.cheminPdf = v; }
    public OffsetDateTime getGenereLe() { return genereLe; }
    public void setGenereLe(OffsetDateTime v) { this.genereLe = v; }
    public Integer getTelechargements() { return telechargements; }
    public void setTelechargements(Integer v) { this.telechargements = v; }
}
