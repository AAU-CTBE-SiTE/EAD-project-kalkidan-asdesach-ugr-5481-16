package et.edu.aau.hotel.inventory;
import et.edu.aau.hotel.inventory.Dtos.*;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional(readOnly = true)
public class AmenityService {
    private final AmenityRepository amenities;
    public AmenityService(AmenityRepository amenities) { this.amenities = amenities; }
    public List<AmenityResponse> list() {
        return amenities.findAll(Sort.by("name")).stream().map(AmenityResponse::of).toList();
    }
    @Transactional
    public AmenityResponse create(AmenityRequest request) {
        if (amenities.existsByNameIgnoreCase(request.name())) {
            throw new Errors.Conflict("Amenity already exists");
        }
        return AmenityResponse.of(amenities.save(new Amenity(request.name())));
    }
}
