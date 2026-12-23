package et.edu.aau.hotel.inventory;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
@Entity
public class RoomType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private int capacity;
    private BigDecimal nightlyPrice;
    private boolean active;
    @ManyToMany
    @JoinTable(name = "room_type_amenity",
            joinColumns = @JoinColumn(name = "room_type_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id"))
    private Set<Amenity> amenities = new HashSet<>();
    public void update(String name, String description, int capacity, BigDecimal nightlyPrice,
                       boolean active, Set<Amenity> newAmenities) {
        this.name = name;
        this.description = description;
        this.capacity = capacity;
        this.nightlyPrice = nightlyPrice;
        this.active = active;
        this.amenities.clear();
        this.amenities.addAll(newAmenities);
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getCapacity() { return capacity; }
    public BigDecimal getNightlyPrice() { return nightlyPrice; }
    public boolean isActive() { return active; }
    public Set<Amenity> getAmenities() { return amenities; }
}
