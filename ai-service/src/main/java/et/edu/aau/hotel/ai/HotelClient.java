package et.edu.aau.hotel.ai;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name = "hotel-service")
public interface HotelClient {
    record RoomType(Long id, String name, int capacity, BigDecimal nightlyPrice, boolean active,
            List<String> amenities) { }
    record RoomTypePage(List<RoomType> content) { }

    @GetMapping("/room-types?active=true&size=50")
    RoomTypePage roomTypes(@RequestHeader("Authorization") String authorization);

    @GetMapping("/room-types/{id}")
    RoomType roomType(@PathVariable("id") Long id, @RequestHeader("Authorization") String authorization);
}