package et.edu.aau.hotel.inventory;
import jakarta.persistence.*;
@Entity
public class Room {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private RoomType roomType;
    private String roomNumber;
    private int floor;
    @Enumerated(EnumType.STRING)
    private OperationalStatus operationalStatus;
    public void update(RoomType roomType, String roomNumber, int floor, OperationalStatus status) {
        this.roomType = roomType;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.operationalStatus = status;
    }
    public Long getId() { return id; }
    public RoomType getRoomType() { return roomType; }
    public String getRoomNumber() { return roomNumber; }
    public int getFloor() { return floor; }
    public OperationalStatus getOperationalStatus() { return operationalStatus; }
}
