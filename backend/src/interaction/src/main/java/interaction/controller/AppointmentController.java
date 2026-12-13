package interaction.controller;

import interaction.dto.AppointmentResponse;
import interaction.dto.CreateAppointmentRequest;
import interaction.service.InteractionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {
    private final InteractionService service;

    public AppointmentController(InteractionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse create(@Valid @RequestBody CreateAppointmentRequest request) {
        return service.createAppointment(request);
    }

    @GetMapping("/upcoming")
    public List<AppointmentResponse> upcoming() {
        return service.upcoming();
    }
}
