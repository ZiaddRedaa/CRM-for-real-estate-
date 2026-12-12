package interaction;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class InteractionController {
    private final InteractionService service;
    public InteractionController(InteractionService service) { this.service = service; }
    @PostMapping("/interactions") @ResponseStatus(HttpStatus.CREATED)
    public InteractionDtos.InteractionResponse createInteraction(@Valid @RequestBody InteractionDtos.CreateInteraction r) {
        return service.createInteraction(r);
    }
    @GetMapping("/clients/{id}/interactions")
    public List<InteractionDtos.InteractionResponse> interactions(@PathVariable Long id) { return service.interactionsFor(id); }
    @PostMapping("/appointments") @ResponseStatus(HttpStatus.CREATED)
    public InteractionDtos.AppointmentResponse createAppointment(@Valid @RequestBody InteractionDtos.CreateAppointment r) {
        return service.createAppointment(r);
    }
    @GetMapping("/appointments/upcoming")
    public List<InteractionDtos.AppointmentResponse> upcoming() { return service.upcoming(); }
}

