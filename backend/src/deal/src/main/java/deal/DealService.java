package deal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class DealService {
    private final DealRepository deals;
    private final ServiceClients services;

    public DealService(DealRepository deals, ServiceClients services) {
        this.deals = deals;
        this.services = services;
    }

    @Transactional
    public DealDtos.Response create(DealDtos.CreateRequest request) {
        services.requireClient(request.clientId());
        if (!"AVAILABLE".equalsIgnoreCase(services.propertyStatus(request.propertyId()))) {
            throw new ConflictException("Property is not Available");
        }
        Deal deal = new Deal(request.clientId(), request.propertyId(), request.agentId());
        return DealDtos.Response.from(deals.save(deal));
    }

    @Transactional(readOnly = true)
    public List<DealDtos.Response> list(Long clientId, Long agentId) {
        List<Deal> records;
        if (clientId != null) {
            records = deals.findByClientId(clientId);
        } else if (agentId != null) {
            records = deals.findByAgentId(agentId);
        } else {
            records = deals.findAll();
        }
        return records.stream().map(DealDtos.Response::from).toList();
    }

    @Transactional
    public DealDtos.Response changeStage(Long id, DealDtos.StageRequest request) {
        Deal deal = deals.findById(id).orElseThrow(() -> new NotFoundException("Deal not found"));
        DealStage next = request.stage();
        if (!allowed(deal.getStage(), next)) {
            throw new ConflictException("Invalid deal stage transition");
        }

        Long propertyId = deal.getPropertyId();
        switch (next) {
            case NEGOTIATION -> {
                if (!"AVAILABLE".equalsIgnoreCase(services.propertyStatus(propertyId))) {
                    throw new ConflictException("Property is not available for reservation");
                }
                services.setPropertyStatus(propertyId, "RESERVED");
            }
            case CLOSED -> {
                if (request.agreedPrice() == null) {
                    throw new ConflictException("agreedPrice is required to close a deal");
                }
                services.setPropertyStatus(propertyId, "SOLD");
                deal.setAgreedPrice(request.agreedPrice());
                deal.setClosedAt(Instant.now());
            }
            case LOST -> {
                if ("RESERVED".equalsIgnoreCase(services.propertyStatus(propertyId))) {
                    services.setPropertyStatus(propertyId, "AVAILABLE");
                }
            }
            default -> { }
        }
        deal.setStage(next);
        return DealDtos.Response.from(deal);
    }

    private boolean allowed(DealStage current, DealStage next) {
        if (next == DealStage.LOST) {
            return current != DealStage.CLOSED && current != DealStage.LOST;
        }
        return switch (current) {
            case INQUIRY -> next == DealStage.VIEWING;
            case VIEWING -> next == DealStage.NEGOTIATION;
            case NEGOTIATION -> next == DealStage.CONTRACT;
            case CONTRACT -> next == DealStage.CLOSED;
            case CLOSED, LOST -> false;
        };
    }
}

