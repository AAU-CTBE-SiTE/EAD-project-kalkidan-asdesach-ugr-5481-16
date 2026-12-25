package et.edu.aau.hotel.booking;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name = "booking_status_history")
public class StatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long bookingId;
    @Enumerated(EnumType.STRING) private BookingStatus status;
    private Long changedBy;
    private Instant changedAt;

    protected StatusHistory() { }
    public StatusHistory(Long bookingId, BookingStatus status, Long changedBy, Instant changedAt) {
        this.bookingId = bookingId;
        this.status = status;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }
    public BookingStatus getStatus() { return status; }
    public Long getChangedBy() { return changedBy; }
    public Instant getChangedAt() { return changedAt; }
}