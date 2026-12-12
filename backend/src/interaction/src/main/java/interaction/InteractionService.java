package interaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
public class InteractionService {
    private final InteractionRepository interactions;
    private final AppointmentRepository appointments;
    private final ServiceClients services;
    public InteractionService(InteractionRepository interactions, AppointmentRepository appointments, ServiceClients services) {
        this.interactions = interactions; this.appointments = appointments; this.services = services;
    }
    @Transactional
    public InteractionDtos.InteractionResponse createInteraction(InteractionDtos.CreateInteraction r) {
        services.requireClient(r.clientId());
        return InteractionDtos.InteractionResponse.from(interactions.save(
                new Interaction(r.clientId(), r.agentId(), r.type(), r.notes(), r.date())));
    }
    @Transactional(readOnly = true)
    public List<InteractionDtos.InteractionResponse> interactionsFor(Long clientId) {
        services.requireClient(clientId);
        return interactions.findByClientIdOrderByDateDesc(clientId).stream().map(InteractionDtos.InteractionResponse::from).toList();
    }
    @Transactional
    public InteractionDtos.AppointmentResponse createAppointment(InteractionDtos.CreateAppointment r) {
        services.requireClient(r.clientId());
        if (r.propertyId() != null) services.requireProperty(r.propertyId());
        if (r.type() == AppointmentType.VIEWING && r.propertyId() == null)
            throw new ConflictException("A viewing appointment requires propertyId");
        if (appointments.existsByAgentIdAndDateTimeAndStatus(r.agentId(), r.dateTime(), AppointmentStatus.SCHEDULED))
            throw new ConflictException("Agent already has a scheduled appointment at that time");
        return InteractionDtos.AppointmentResponse.from(appointments.save(
                new Appointment(r.clientId(), r.propertyId(), r.agentId(), r.dateTime(), r.type())));
    }
    @Transactional(readOnly = true)
    public List<InteractionDtos.AppointmentResponse> upcoming() {
        return appointments.findByDateTimeAfterAndStatusOrderByDateTimeAsc(Instant.now(), AppointmentStatus.SCHEDULED)
                .stream().map(InteractionDtos.AppointmentResponse::from).toList();
    }
}

