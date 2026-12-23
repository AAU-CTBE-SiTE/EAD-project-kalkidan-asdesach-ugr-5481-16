package et.edu.aau.hotel.inventory;
import et.edu.aau.hotel.inventory.Dtos.*;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional(readOnly = true)
public class RoomTypeService {
    private final RoomTypeRepository types;
    private final AmenityRepository amenities;
    public RoomTypeService(RoomTypeRepository types, AmenityRepository amenities) {
        this.types = types;
        this.amenities = amenities;
    }
    public PageResponse<RoomTypeResponse> search(String name, Integer minCapacity, BigDecimal maxPrice,
                                                 Boolean active, Pageable pageable) {
        Dtos.checkSort(pageable, "name", "capacity", "nightlyPrice", "id");
        Specification<RoomType> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (name != null) p.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            if (minCapacity != null) p.add(cb.greaterThanOrEqualTo(root.get("capacity"), minCapacity));
            if (maxPrice != null) p.add(cb.lessThanOrEqualTo(root.get("nightlyPrice"), maxPrice));
            if (active != null) p.add(cb.equal(root.get("active"), active));
            return cb.and(p.toArray(Predicate[]::new));
        };
        return PageResponse.from(types.findAll(spec, pageable).map(RoomTypeResponse::of));
    }
    public RoomTypeResponse get(Long id) {
        return RoomTypeResponse.of(find(id));
    }
    @Transactional
    public RoomTypeResponse create(RoomTypeRequest request) {
        if (types.existsByNameIgnoreCase(request.name())) {
            throw new Errors.Conflict("Room type name already exists");
        }
        RoomType type = new RoomType();
        apply(type, request);
        return RoomTypeResponse.of(types.save(type));
    }
    @Transactional
    public RoomTypeResponse update(Long id, RoomTypeRequest request) {
        RoomType type = find(id);
        if (types.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new Errors.Conflict("Room type name already exists");
        }
        apply(type, request);
        return RoomTypeResponse.of(type);
    }
    private RoomType find(Long id) {
        return types.findById(id).orElseThrow(() -> new Errors.NotFound("Room type " + id + " not found"));
    }
    private void apply(RoomType type, RoomTypeRequest r) {
        Set<Long> ids = r.amenityIds() == null ? Set.of() : r.amenityIds();
        Set<Amenity> found = new HashSet<>(amenities.findAllById(ids));
        if (found.size() != ids.size()) {
            throw new Errors.NotFound("One or more amenities do not exist");
        }
        type.update(r.name(), r.description(), r.capacity(), r.nightlyPrice(), r.active(), found);
    }
}
