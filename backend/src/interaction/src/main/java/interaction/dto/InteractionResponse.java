package interaction.dto;

import interaction.entity.Interaction;
import interaction.entity.InteractionType;

import java.time.Instant;

public record InteractionResponse(Long id, Long clientId, Long agentId,
                                  InteractionType type, String notes, Instant date) {
    public static InteractionResponse from(Interaction interaction) {
        return new InteractionResponse(interaction.getId(), interaction.getClientId(), interaction.getAgentId(),
            interaction.getType(), interaction.getNotes(), interaction.getDate());
    }
}
