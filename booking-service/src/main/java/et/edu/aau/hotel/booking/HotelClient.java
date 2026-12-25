package et.edu.aau.hotel.booking;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
@FeignClient(name = "hotel-service")
public interface HotelClient {
    record RoomType(Long id, String name, int capacity, BigDecimal nightlyPrice, boolean active) { }
    record Room(Long id, String roomNumber) { }

    @GetMapping("/room-types/{id}")
    RoomType roomType(@PathVariable("id") Long id, @RequestHeader("Authorization") String authorization);

    @GetMapping("/room-types/{id}/rooms/active")
    List<Room> activeRooms(@PathVariable("id") Long id, @RequestHeader("Authorization") String authorization);
}