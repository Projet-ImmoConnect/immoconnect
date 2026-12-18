package ci.immoconnect.backendadmin.entite;

import ci.immoconnect.commun.enums.StatutPiece;
import ci.immoconnect.commun.enums.TypePiece;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "pieces_administratives")
public class PieceAdministrative {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false, updatable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id", updatable = false)
    private Bien bien;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_piece", nullable = false, length = 30, updatable = false)
    private TypePiece typePiece;

    @Column(name = "numero_piece", length = 50, updatable = false)
    private String numeroPiece;

    @Column(name = "date_expiration", updatable = false)
    private LocalDate dateExpiration;

    @Column(name = "chemin_fichier", nullable = false, length = 255, updatable = false)
    private String cheminFichier;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutPiece statut = StatutPiece.DEPOSEE;

    @Column(name = "motif_refus", length = 255)
    private String motifRefus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verifiee_par")
    private Administrateur verifieePar;

    @Column(name = "verifiee_le")
    private OffsetDateTime verifieeLe;

    @Column(name = "deposee_le", nullable = false, updatable = false)
    private OffsetDateTime deposeeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur v) { this.utilisateur = v; }
    public Bien getBien() { return bien; }
    public void setBien(Bien v) { this.bien = v; }
    public TypePiece getTypePiece() { return typePiece; }
    public void setTypePiece(TypePiece v) { this.typePiece = v; }
    public String getNumeroPiece() { return numeroPiece; }
    public void setNumeroPiece(String v) { this.numeroPiece = v; }
    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate v) { this.dateExpiration = v; }
    public String getCheminFichier() { return cheminFichier; }
    public void setCheminFichier(String v) { this.cheminFichier = v; }
    public StatutPiece getStatut() { return statut; }
    public void setStatut(StatutPiece v) { this.statut = v; }
    public String getMotifRefus() { return motifRefus; }
    public void setMotifRefus(String v) { this.motifRefus = v; }
    public Administrateur getVerifieePar() { return verifieePar; }
    public void setVerifieePar(Administrateur v) { this.verifieePar = v; }
    public OffsetDateTime getVerifieeLe() { return verifieeLe; }
    public void setVerifieeLe(OffsetDateTime v) { this.verifieeLe = v; }
    public OffsetDateTime getDeposeeLe() { return deposeeLe; }
    public void setDeposeeLe(OffsetDateTime v) { this.deposeeLe = v; }
}
