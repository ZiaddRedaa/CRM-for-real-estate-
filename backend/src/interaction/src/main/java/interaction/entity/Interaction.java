package interaction.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "interactions")
public class Interaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private Long clientId;
    @Column(nullable = false) private Long agentId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private InteractionType type;
    @Column(length = 2000) private String notes;
    @Column(nullable = false) private Instant date;
    protected Interaction() {}
    public Interaction(Long clientId, Long agentId, InteractionType type, String notes, Instant date) {
        this.clientId=clientId; this.agentId=agentId; this.type=type; this.notes=notes; this.date=date;
    }
    public Long getId(){return id;} public Long getClientId(){return clientId;} public Long getAgentId(){return agentId;}
    public InteractionType getType(){return type;} public String getNotes(){return notes;} public Instant getDate(){return date;}
}

