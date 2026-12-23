package et.edu.aau.hotel.inventory;
import et.edu.aau.hotel.inventory.Dtos.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/room-types")
public class RoomTypeController {
    private final RoomTypeService service;
    private final RoomService rooms;
    public RoomTypeController(RoomTypeService service, RoomService rooms) {
        this.service = service;
        this.rooms = rooms;
    }
    @GetMapping
    public PageResponse<RoomTypeResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return service.search(name, minCapacity, maxPrice, active, pageable);
    }
    @GetMapping("/{id}")
    public RoomTypeResponse get(@PathVariable Long id) { return service.get(id); }
    @GetMapping("/{id}/rooms/active")
    public List<RoomSummary> activeRooms(@PathVariable Long id) { return rooms.activeRooms(id); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomTypeResponse create(@Valid @RequestBody RoomTypeRequest request) { return service.create(request); }
    @PutMapping("/{id}")
    public RoomTypeResponse update(@PathVariable Long id, @Valid @RequestBody RoomTypeRequest request) {
        return service.update(id, request);
    }
}
