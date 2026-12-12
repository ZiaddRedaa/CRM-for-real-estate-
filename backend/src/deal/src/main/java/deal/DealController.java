package deal;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/deals")
public class DealController {
    private final DealService service;
    public DealController(DealService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public DealDtos.Response create(@Valid @RequestBody DealDtos.CreateRequest r) { return service.create(r); }
    @GetMapping
    public List<DealDtos.Response> list(@RequestParam(required = false) Long clientId,
                                       @RequestParam(required = false) Long agentId) { return service.list(clientId, agentId); }
    @PutMapping("/{id}/stage")
    public DealDtos.Response changeStage(@PathVariable Long id, @Valid @RequestBody DealDtos.StageRequest r) {
        return service.changeStage(id, r);
    }
}

