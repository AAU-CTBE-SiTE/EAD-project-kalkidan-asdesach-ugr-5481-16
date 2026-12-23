package et.edu.aau.hotel.inventory;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AmenityRepository extends JpaRepository<Amenity, Long> {
    boolean existsByNameIgnoreCase(String name);
}
