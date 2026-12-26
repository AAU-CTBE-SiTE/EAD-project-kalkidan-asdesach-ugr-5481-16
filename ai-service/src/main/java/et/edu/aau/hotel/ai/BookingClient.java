package et.edu.aau.hotel.ai;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name = "booking-service")
public interface BookingClient {
    record Availability(Long roomTypeId, String roomTypeName, long nights, BigDecimal nightlyPrice,
            BigDecimal totalPrice, int availableRooms) { }
    record Booking(Long id, String reference, Long guestId, String roomNumber, String roomTypeName,
            LocalDate checkIn, LocalDate checkOut, BigDecimal totalPrice, String status) { }
    record BookingPage(List<Booking> content) { }
    record BookingDetail(Booking booking) { }

    @GetMapping("/availability")
    Availability availability(@RequestParam("roomTypeId") Long roomTypeId,
            @RequestParam("checkIn") String checkIn, @RequestParam("checkOut") String checkOut,
            @RequestHeader("Authorization") String authorization);

    @GetMapping("/bookings?size=100")
    BookingPage bookings(@RequestHeader("Authorization") String authorization);

    @GetMapping("/bookings/{id}")
    BookingDetail booking(@PathVariable("id") Long id, @RequestHeader("Authorization") String authorization);
}