package et.edu.aau.hotel.booking;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("select b.roomId from Booking b where b.roomTypeId = :typeId and b.status in :statuses "
            + "and b.checkIn < :checkOut and b.checkOut > :checkIn")
    List<Long> busyRooms(@Param("typeId") Long typeId, @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut, @Param("statuses") List<BookingStatus> statuses);
    Page<Booking> findByGuestId(Long guestId, Pageable pageable);
    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);
    Page<Booking> findByGuestIdAndStatus(Long guestId, BookingStatus status, Pageable pageable);
}