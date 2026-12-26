package et.edu.aau.hotel.ai;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
class HotelToolsTest {
    private final BookingClient bookings = mock(BookingClient.class);
    private final HotelTools tools = new HotelTools(mock(HotelClient.class), bookings, "Bearer x", 1L);

    private BookingClient.Booking booking(long id, long guest) {
        return new BookingClient.Booking(id, "BK-" + id, guest, "101", "Suite", LocalDate.now(),
                LocalDate.now().plusDays(1), BigDecimal.TEN, "PENDING");
    }
    @Test
    void myBookingsShowsOnlyTheSignedInUser() {
        when(bookings.bookings("Bearer x"))
                .thenReturn(new BookingClient.BookingPage(List.of(booking(1, 1), booking(2, 9))));
        tools.getMyBookings();
        assertEquals(1, tools.cards.size());
        assertEquals(List.of("getMyBookings"), tools.used);
    }
    @Test
    void anotherGuestsBookingIsHidden() {
        when(bookings.booking(2L, "Bearer x"))
                .thenReturn(new BookingClient.BookingDetail(booking(2, 9)));
        tools.getBookingDetails(2L);
        assertTrue(tools.cards.isEmpty());
    }
}