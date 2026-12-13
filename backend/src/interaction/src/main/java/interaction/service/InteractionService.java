package interaction.service;

import interaction.dto.AppointmentResponse;
import interaction.dto.CreateAppointmentRequest;
import interaction.dto.CreateInteractionRequest;
import interaction.dto.InteractionResponse;
import interaction.entity.Appointment;
import interaction.entity.AppointmentStatus;
import interaction.entity.AppointmentType;
import interaction.entity.Interaction;
import interaction.exception.ConflictException;
import interaction.repo.AppointmentRepository;
import interaction.repo.InteractionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class InteractionService {
    private final InteractionRepository interactions;
    private final AppointmentRepository appointments;
    private final ServiceClients services;

    public InteractionService(InteractionRepository interactions, AppointmentRepository appointments,
                              ServiceClients services) {
        this.interactions = interactions;
        this.appointments = appointments;
        this.services = services;
    }

    @Transactional
    public InteractionResponse createInteraction(CreateInteractionRequest request) {
        services.requireClient(request.clientId());
        Interaction interaction = new Interaction(request.clientId(), request.agentId(), request.type(),
            request.notes(), request.date());
        return InteractionResponse.from(interactions.save(interaction));
    }

    @Transactional(readOnly = true)
    public List<InteractionResponse> interactionsFor(Long clientId) {
        services.requireClient(clientId);
        return interactions.findByClientIdOrderByDateDesc(clientId).stream()
            .map(InteractionResponse::from)
            .toList();
    }

    @Transactional
    public AppointmentResponse createAppointment(CreateAppointmentRequest request) {
        services.requireClient(request.clientId());
        if (request.type() == AppointmentType.VIEWING && request.propertyId() == null) {
            throw new ConflictException("A viewing appointment requires propertyId");
        }
        if (request.propertyId() != null) {
            services.requireProperty(request.propertyId());
        }
        if (appointments.existsByAgentIdAndDateTimeAndStatus(
                request.agentId(), request.dateTime(), AppointmentStatus.SCHEDULED)) {
            throw new ConflictException("Agent already has a scheduled appointment at that time");
        }
        Appointment appointment = new Appointment(request.clientId(), request.propertyId(), request.agentId(),
            request.dateTime(), request.type());
        return AppointmentResponse.from(appointments.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> upcoming() {
        return appointments.findByDateTimeAfterAndStatusOrderByDateTimeAsc(Instant.now(), AppointmentStatus.SCHEDULED)
            .stream()
            .map(AppointmentResponse::from)
            .toList();
    }
}
