package et.edu.aau.hotel.booking;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByBookingIdOrderById(Long bookingId);
}