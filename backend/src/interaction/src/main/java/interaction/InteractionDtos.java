package interaction;

import jakarta.validation.constraints.*;
import java.time.Instant;

public final class InteractionDtos {
    private InteractionDtos(){}
    public record CreateInteraction(@NotNull @Positive Long clientId, @NotNull @Positive Long agentId,
                                    @NotNull InteractionType type, @Size(max=2000) String notes,
                                    @NotNull Instant date){}
    public record CreateAppointment(@NotNull @Positive Long clientId, @Positive Long propertyId,
                                    @NotNull @Positive Long agentId, @NotNull @Future Instant dateTime,
                                    @NotNull AppointmentType type){}
    public record InteractionResponse(Long id, Long clientId, Long agentId, InteractionType type, String notes, Instant date){
        static InteractionResponse from(Interaction i){return new InteractionResponse(i.getId(),i.getClientId(),i.getAgentId(),i.getType(),i.getNotes(),i.getDate());}
    }
    public record AppointmentResponse(Long id, Long clientId, Long propertyId, Long agentId, Instant dateTime,
                                      AppointmentStatus status, AppointmentType type){
        static AppointmentResponse from(Appointment a){return new AppointmentResponse(a.getId(),a.getClientId(),a.getPropertyId(),a.getAgentId(),a.getDateTime(),a.getStatus(),a.getType());}
    }
}

