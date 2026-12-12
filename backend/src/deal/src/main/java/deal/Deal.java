package deal;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "deals")
public class Deal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long clientId;
    @Column(nullable = false) private Long propertyId;
    @Column(nullable = false) private Long agentId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private DealStage stage = DealStage.INQUIRY;
    @Column(precision = 18, scale = 2) private BigDecimal agreedPrice;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    private Instant closedAt;

    protected Deal() {}
    public Deal(Long clientId, Long propertyId, Long agentId) {
        this.clientId = clientId; this.propertyId = propertyId; this.agentId = agentId;
    }
    public Long getId() { return id; }
    public Long getClientId() { return clientId; }
    public Long getPropertyId() { return propertyId; }
    public Long getAgentId() { return agentId; }
    public DealStage getStage() { return stage; }
    public BigDecimal getAgreedPrice() { return agreedPrice; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getClosedAt() { return closedAt; }
    void setStage(DealStage stage) { this.stage = stage; }
    void setAgreedPrice(BigDecimal agreedPrice) { this.agreedPrice = agreedPrice; }
    void setClosedAt(Instant closedAt) { this.closedAt = closedAt; }
}

