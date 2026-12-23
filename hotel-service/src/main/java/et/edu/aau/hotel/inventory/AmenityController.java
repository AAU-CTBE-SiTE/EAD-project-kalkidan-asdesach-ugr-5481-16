package et.edu.aau.hotel.inventory;
import et.edu.aau.hotel.inventory.Dtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/amenities")
public class AmenityController {
    private final AmenityService service;
    public AmenityController(AmenityService service) { this.service = service; }
    @GetMapping
    public List<AmenityResponse> list() { return service.list(); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AmenityResponse create(@Valid @RequestBody AmenityRequest request) { return service.create(request); }
}
