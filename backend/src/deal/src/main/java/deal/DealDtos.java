package deal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

public final class DealDtos {
    private DealDtos() {}
    public record CreateRequest(@NotNull @Positive Long clientId, @NotNull @Positive Long propertyId,
                                @NotNull @Positive Long agentId) {}
    public record StageRequest(@NotNull DealStage stage, @Positive BigDecimal agreedPrice) {}
    public record Response(Long id, Long clientId, Long propertyId, Long agentId, DealStage stage,
                           BigDecimal agreedPrice, Instant createdAt, Instant closedAt) {
        static Response from(Deal d) {
            return new Response(d.getId(), d.getClientId(), d.getPropertyId(), d.getAgentId(), d.getStage(),
                    d.getAgreedPrice(), d.getCreatedAt(), d.getClosedAt());
        }
    }
}

