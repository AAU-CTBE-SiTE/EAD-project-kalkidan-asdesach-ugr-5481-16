package et.edu.aau.hotel.inventory;
import et.edu.aau.hotel.inventory.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/rooms")
public class RoomController {
    private final RoomService service;
    public RoomController(RoomService service) { this.service = service; }
    @GetMapping
    public PageResponse<RoomResponse> search(
            @RequestParam(required = false) Long roomTypeId,
            @RequestParam(required = false) OperationalStatus status,
            @RequestParam(required = false) Integer floor,
            @PageableDefault(size = 10, sort = "roomNumber") Pageable pageable) {
        return service.search(roomTypeId, status, floor, pageable);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@Valid @RequestBody RoomRequest request) { return service.create(request); }
    @PutMapping("/{id}")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return service.update(id, request);
    }
}
