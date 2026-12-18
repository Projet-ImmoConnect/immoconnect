package ci.immoconnect.backendadmin.entite;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(schema = "immoconnect", name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false, updatable = false)
    private Conversation conversation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expediteur_id", nullable = false, updatable = false)
    private Utilisateur expediteur;

    @Column(name = "contenu", nullable = false, updatable = false)
    private String contenu;

    @Column(name = "envoye_le", nullable = false, updatable = false)
    private OffsetDateTime envoyeLe = OffsetDateTime.now();

    @Column(name = "lu_le", updatable = false)
    private OffsetDateTime luLe;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public Conversation getConversation() { return conversation; }
    public void setConversation(Conversation v) { this.conversation = v; }
    public Utilisateur getExpediteur() { return expediteur; }
    public void setExpediteur(Utilisateur v) { this.expediteur = v; }
    public String getContenu() { return contenu; }
    public void setContenu(String v) { this.contenu = v; }
    public OffsetDateTime getEnvoyeLe() { return envoyeLe; }
    public void setEnvoyeLe(OffsetDateTime v) { this.envoyeLe = v; }
    public OffsetDateTime getLuLe() { return luLe; }
    public void setLuLe(OffsetDateTime v) { this.luLe = v; }
}
