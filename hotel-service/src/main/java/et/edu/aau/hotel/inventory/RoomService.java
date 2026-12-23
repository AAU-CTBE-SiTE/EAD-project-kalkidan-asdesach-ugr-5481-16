package et.edu.aau.hotel.inventory;
import et.edu.aau.hotel.inventory.Dtos.*;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional(readOnly = true)
public class RoomService {
    private final RoomRepository rooms;
    private final RoomTypeRepository types;
    public RoomService(RoomRepository rooms, RoomTypeRepository types) {
        this.rooms = rooms;
        this.types = types;
    }
    public PageResponse<RoomResponse> search(Long roomTypeId, OperationalStatus status, Integer floor,
                                             Pageable pageable) {
        Dtos.checkSort(pageable, "roomNumber", "floor", "id");
        Specification<Room> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (roomTypeId != null) p.add(cb.equal(root.get("roomType").get("id"), roomTypeId));
            if (status != null) p.add(cb.equal(root.get("operationalStatus"), status));
            if (floor != null) p.add(cb.equal(root.get("floor"), floor));
            return cb.and(p.toArray(Predicate[]::new));
        };
        return PageResponse.from(rooms.findAll(spec, pageable).map(RoomResponse::of));
    }
    public List<RoomSummary> activeRooms(Long roomTypeId) {
        findType(roomTypeId);
        return rooms.findByRoomTypeIdAndOperationalStatusOrderByRoomNumber(roomTypeId, OperationalStatus.ACTIVE)
                .stream().map(r -> new RoomSummary(r.getId(), r.getRoomNumber())).toList();
    }
    @Transactional
    public RoomResponse create(RoomRequest request) {
        if (rooms.existsByRoomNumber(request.roomNumber())) {
            throw new Errors.Conflict("Room number already exists");
        }
        Room room = new Room();
        apply(room, request);
        return RoomResponse.of(rooms.save(room));
    }
    @Transactional
    public RoomResponse update(Long id, RoomRequest request) {
        Room room = rooms.findById(id).orElseThrow(() -> new Errors.NotFound("Room " + id + " not found"));
        if (rooms.existsByRoomNumberAndIdNot(request.roomNumber(), id)) {
            throw new Errors.Conflict("Room number already exists");
        }
        apply(room, request);
        return RoomResponse.of(room);
    }
    private void apply(Room room, RoomRequest r) {
        room.update(findType(r.roomTypeId()), r.roomNumber(), r.floor(), r.operationalStatus());
    }
    private RoomType findType(Long id) {
        return types.findById(id).orElseThrow(() -> new Errors.NotFound("Room type " + id + " not found"));
    }
}
