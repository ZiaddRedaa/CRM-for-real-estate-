package interaction.dto;

import interaction.entity.InteractionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateInteractionRequest(
    @NotNull @Positive Long clientId,
    @NotNull @Positive Long agentId,
    @NotNull InteractionType type,
    @Size(max = 2000) String notes,
    @NotNull Instant date
) {}
