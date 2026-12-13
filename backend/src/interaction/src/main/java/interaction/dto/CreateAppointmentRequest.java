package interaction.dto;

import interaction.entity.AppointmentType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record CreateAppointmentRequest(
    @NotNull @Positive Long clientId,
    @Positive Long propertyId,
    @NotNull @Positive Long agentId,
    @NotNull @Future Instant dateTime,
    @NotNull AppointmentType type
) {}
