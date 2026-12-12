package deal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
public class DealService {
    private final DealRepository deals;
    private final ServiceClients services;
    public DealService(DealRepository deals, ServiceClients services) { this.deals = deals; this.services = services; }

    @Transactional
    public DealDtos.Response create(DealDtos.CreateRequest r) {
        services.requireClient(r.clientId());
        if (!"AVAILABLE".equalsIgnoreCase(services.propertyStatus(r.propertyId())))
            throw new ConflictException("Property is not Available");
        return DealDtos.Response.from(deals.save(new Deal(r.clientId(), r.propertyId(), r.agentId())));
    }
    @Transactional(readOnly = true)
    public List<DealDtos.Response> list(Long clientId, Long agentId) {
        List<Deal> values = clientId != null ? deals.findByClientId(clientId)
                : agentId != null ? deals.findByAgentId(agentId) : deals.findAll();
        return values.stream().map(DealDtos.Response::from).toList();
    }
    @Transactional
    public DealDtos.Response changeStage(Long id, DealDtos.StageRequest r) {
        Deal deal = deals.findById(id).orElseThrow(() -> new NotFoundException("Deal not found"));
        DealStage next = r.stage();
        if (!allowed(deal.getStage(), next)) throw new ConflictException("Invalid deal stage transition");
        if (next == DealStage.NEGOTIATION) {
            if (!"AVAILABLE".equalsIgnoreCase(services.propertyStatus(deal.getPropertyId())))
                throw new ConflictException("Property is not available for reservation");
            services.setPropertyStatus(deal.getPropertyId(), "RESERVED");
        } else if (next == DealStage.CLOSED) {
            if (r.agreedPrice() == null) throw new ConflictException("agreedPrice is required to close a deal");
            services.setPropertyStatus(deal.getPropertyId(), "SOLD");
            deal.setAgreedPrice(r.agreedPrice()); deal.setClosedAt(Instant.now());
        } else if (next == DealStage.LOST && "RESERVED".equalsIgnoreCase(services.propertyStatus(deal.getPropertyId()))) {
            services.setPropertyStatus(deal.getPropertyId(), "AVAILABLE");
        }
        deal.setStage(next);
        return DealDtos.Response.from(deal);
    }
    private boolean allowed(DealStage current, DealStage next) {
        if (next == DealStage.LOST) return current != DealStage.CLOSED && current != DealStage.LOST;
        return switch (current) {
            case INQUIRY -> next == DealStage.VIEWING;
            case VIEWING -> next == DealStage.NEGOTIATION;
            case NEGOTIATION -> next == DealStage.CONTRACT;
            case CONTRACT -> next == DealStage.CLOSED;
            case CLOSED, LOST -> false;
        };
    }
}

