package interaction.controller;

import interaction.dto.CreateInteractionRequest;
import interaction.dto.InteractionResponse;
import interaction.service.InteractionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class InteractionController {
    private final InteractionService service;

    public InteractionController(InteractionService service) {
        this.service = service;
    }

    @PostMapping("/interactions")
    @ResponseStatus(HttpStatus.CREATED)
    public InteractionResponse create(@Valid @RequestBody CreateInteractionRequest request) {
        return service.createInteraction(request);
    }

    @GetMapping("/clients/{id}/interactions")
    public List<InteractionResponse> list(@PathVariable Long id) {
        return service.interactionsFor(id);
    }
}
