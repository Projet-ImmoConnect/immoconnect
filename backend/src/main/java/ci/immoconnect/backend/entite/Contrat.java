package ci.immoconnect.backend.entite;

import ci.immoconnect.commun.enums.StatutContrat;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "contrats")
public class Contrat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, length = 12)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "logement_id", nullable = false)
    private Logement logement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "locataire_id", nullable = false)
    private Utilisateur locataire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "code_invitation_id")
    private CodeInvitation codeInvitation;

    @Column(name = "debut", nullable = false)
    private LocalDate debut;

    @Column(name = "duree_mois", nullable = false)
    private Integer dureeMois;

    @Column(name = "loyer_fcfa", nullable = false, precision = 12, scale = 0)
    private BigDecimal loyerFcfa;

    @Column(name = "charges_fcfa", nullable = false, precision = 12, scale = 0)
    private BigDecimal chargesFcfa = new BigDecimal("0");

    @Column(name = "jour_echeance", nullable = false)
    private Integer jourEcheance;

    @Column(name = "caution_fcfa", nullable = false, precision = 12, scale = 0)
    private BigDecimal cautionFcfa;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutContrat statut = StatutContrat.BROUILLON;

    @Column(name = "propose_le")
    private OffsetDateTime proposeLe;

    @Column(name = "accepte_le")
    private OffsetDateTime accepteLe;

    @Column(name = "resilie_le")
    private OffsetDateTime resilieLe;

    @Column(name = "chemin_pdf", length = 255)
    private String cheminPdf;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public String getNumero() { return numero; }
    public void setNumero(String v) { this.numero = v; }
    public Logement getLogement() { return logement; }
    public void setLogement(Logement v) { this.logement = v; }
    public Utilisateur getLocataire() { return locataire; }
    public void setLocataire(Utilisateur v) { this.locataire = v; }
    public CodeInvitation getCodeInvitation() { return codeInvitation; }
    public void setCodeInvitation(CodeInvitation v) { this.codeInvitation = v; }
    public LocalDate getDebut() { return debut; }
    public void setDebut(LocalDate v) { this.debut = v; }
    public Integer getDureeMois() { return dureeMois; }
    public void setDureeMois(Integer v) { this.dureeMois = v; }
    public BigDecimal getLoyerFcfa() { return loyerFcfa; }
    public void setLoyerFcfa(BigDecimal v) { this.loyerFcfa = v; }
    public BigDecimal getChargesFcfa() { return chargesFcfa; }
    public void setChargesFcfa(BigDecimal v) { this.chargesFcfa = v; }
    public Integer getJourEcheance() { return jourEcheance; }
    public void setJourEcheance(Integer v) { this.jourEcheance = v; }
    public BigDecimal getCautionFcfa() { return cautionFcfa; }
    public void setCautionFcfa(BigDecimal v) { this.cautionFcfa = v; }
    public StatutContrat getStatut() { return statut; }
    public void setStatut(StatutContrat v) { this.statut = v; }
    public OffsetDateTime getProposeLe() { return proposeLe; }
    public void setProposeLe(OffsetDateTime v) { this.proposeLe = v; }
    public OffsetDateTime getAccepteLe() { return accepteLe; }
    public void setAccepteLe(OffsetDateTime v) { this.accepteLe = v; }
    public OffsetDateTime getResilieLe() { return resilieLe; }
    public void setResilieLe(OffsetDateTime v) { this.resilieLe = v; }
    public String getCheminPdf() { return cheminPdf; }
    public void setCheminPdf(String v) { this.cheminPdf = v; }
}
