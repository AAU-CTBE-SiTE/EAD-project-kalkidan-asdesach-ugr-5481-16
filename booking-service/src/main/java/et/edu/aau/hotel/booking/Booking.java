package et.edu.aau.hotel.booking;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
@Entity
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String reference;
    private Long guestId;
    private String guestName;
    private Long roomId;
    private String roomNumber;
    private Long roomTypeId;
    private String roomTypeName;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int guests;
    private BigDecimal nightlyPrice;
    private BigDecimal totalPrice;
    @Enumerated(EnumType.STRING) private BookingStatus status;
    private Instant createdAt;
    @Version private Long version;

    protected Booking() { }
    public Booking(String reference, Long guestId, String guestName, Long roomId, String roomNumber,
            Long roomTypeId, String roomTypeName, LocalDate checkIn, LocalDate checkOut, int guests,
            BigDecimal nightlyPrice, BigDecimal totalPrice, Instant createdAt) {
        this.reference = reference;
        this.guestId = guestId;
        this.guestName = guestName;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.roomTypeId = roomTypeId;
        this.roomTypeName = roomTypeName;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guests = guests;
        this.nightlyPrice = nightlyPrice;
        this.totalPrice = totalPrice;
        this.createdAt = createdAt;
        this.status = BookingStatus.PENDING;
    }
    public Long getId() { return id; }
    public String getReference() { return reference; }
    public Long getGuestId() { return guestId; }
    public String getGuestName() { return guestName; }
    public Long getRoomId() { return roomId; }
    public String getRoomNumber() { return roomNumber; }
    public Long getRoomTypeId() { return roomTypeId; }
    public String getRoomTypeName() { return roomTypeName; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getGuests() { return guests; }
    public BigDecimal getNightlyPrice() { return nightlyPrice; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public BookingStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    void setStatus(BookingStatus status) { this.status = status; }
}