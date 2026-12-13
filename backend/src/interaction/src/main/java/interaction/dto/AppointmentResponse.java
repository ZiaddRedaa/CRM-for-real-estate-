package interaction.dto;

import interaction.entity.Appointment;
import interaction.entity.AppointmentStatus;
import interaction.entity.AppointmentType;

import java.time.Instant;

public record AppointmentResponse(Long id, Long clientId, Long propertyId, Long agentId,
                                  Instant dateTime, AppointmentStatus status, AppointmentType type) {
    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(appointment.getId(), appointment.getClientId(), appointment.getPropertyId(),
            appointment.getAgentId(), appointment.getDateTime(), appointment.getStatus(), appointment.getType());
    }
}
