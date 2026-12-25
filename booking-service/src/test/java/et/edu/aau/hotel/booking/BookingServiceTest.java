package et.edu.aau.hotel.booking;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionTemplate;
class BookingServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    private final BookingRepository bookings = mock(BookingRepository.class);
    private final BookingRules rules = mock(BookingRules.class);
    private final BookingService service = new BookingService(bookings, mock(HistoryRepository.class),
            mock(HotelCatalog.class), rules,
            Clock.fixed(Instant.parse("2027-01-10T09:00:00Z"), ZoneOffset.UTC), mock(TransactionTemplate.class));
    private final Caller guest = new Caller(1L, "Guest", List.of("GUEST"), "Bearer x");
    private final Caller desk = new Caller(2L, "Desk", List.of("RECEPTIONIST"), "Bearer y");

    private void existingBooking() {
        Booking booking = new Booking("BK-1", 1L, "Guest", 1L, "101", 1L, "Suite", TODAY, TODAY.plusDays(2), 1,
                BigDecimal.TEN, BigDecimal.TEN, Instant.now());
        when(bookings.findById(5L)).thenReturn(Optional.of(booking));
    }

    @Test
    void rejectsTooManyNights() {
        when(rules.maxNights()).thenReturn(14);
        assertThrows(Errors.BadRequest.class,
                () -> service.availability(1L, TODAY, TODAY.plusDays(15), guest));
    }
    @Test
    void guestCannotConfirm() {
        assertThrows(Errors.Forbidden.class, () -> service.confirm(5L, guest));
    }
    @Test
    void pendingCannotCheckOut() {
        existingBooking();
        assertThrows(Errors.Conflict.class, () -> service.checkOut(5L, desk));
    }
    @Test
    void guestCannotCancelOnCheckInDay() {
        existingBooking();
        assertThrows(Errors.Conflict.class, () -> service.cancel(5L, guest));
    }
}