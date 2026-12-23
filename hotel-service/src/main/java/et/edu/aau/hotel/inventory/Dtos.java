package et.edu.aau.hotel.inventory;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public final class Dtos {
    private Dtos() { }
    public record AmenityRequest(@NotBlank @Size(max = 60) String name) { }
    public record AmenityResponse(Long id, String name) {
        static AmenityResponse of(Amenity a) { return new AmenityResponse(a.getId(), a.getName()); }
    }
    public record RoomTypeRequest(
            @NotBlank @Size(max = 80) String name,
            @Size(max = 500) String description,
            @NotNull @Min(1) @Max(10) Integer capacity,
            @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal nightlyPrice,
            @NotNull Boolean active,
            Set<Long> amenityIds) { }
    public record RoomTypeResponse(Long id, String name, String description, int capacity,
                                   BigDecimal nightlyPrice, boolean active, List<String> amenities) {
        static RoomTypeResponse of(RoomType t) {
            return new RoomTypeResponse(t.getId(), t.getName(), t.getDescription(), t.getCapacity(),
                    t.getNightlyPrice(), t.isActive(),
                    t.getAmenities().stream().map(Amenity::getName).sorted().toList());
        }
    }
    public record RoomRequest(
            @NotNull Long roomTypeId,
            @NotBlank @Size(max = 10) String roomNumber,
            @NotNull @Min(0) @Max(100) Integer floor,
            @NotNull OperationalStatus operationalStatus) { }
    public record RoomResponse(Long id, String roomNumber, int floor, OperationalStatus operationalStatus,
                               Long roomTypeId, String roomTypeName) {
        static RoomResponse of(Room r) {
            return new RoomResponse(r.getId(), r.getRoomNumber(), r.getFloor(), r.getOperationalStatus(),
                    r.getRoomType().getId(), r.getRoomType().getName());
        }
    }
    public record RoomSummary(Long id, String roomNumber) { }
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
        static <T> PageResponse<T> from(Page<T> p) {
            return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(),
                    p.getTotalElements(), p.getTotalPages());
        }
    }
    static void checkSort(Pageable pageable, String... allowed) {
        Set<String> names = Set.of(allowed);
        pageable.getSort().forEach(order -> {
            if (!names.contains(order.getProperty())) {
                throw new IllegalArgumentException("Cannot sort by " + order.getProperty());
            }
        });
    }
}
