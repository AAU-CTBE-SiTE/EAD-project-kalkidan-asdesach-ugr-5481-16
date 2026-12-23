package et.edu.aau.hotel.inventory;
import jakarta.persistence.*;
@Entity
public class Amenity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    protected Amenity() { }
    public Amenity(String name) { this.name = name; }
    public Long getId() { return id; }
    public String getName() { return name; }
}
