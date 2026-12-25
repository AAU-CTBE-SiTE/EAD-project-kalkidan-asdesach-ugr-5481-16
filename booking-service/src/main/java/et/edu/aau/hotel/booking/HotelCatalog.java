package et.edu.aau.hotel.booking;
import feign.FeignException;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
@Component
public class HotelCatalog {
    private final HotelClient client;
    public HotelCatalog(HotelClient client) { this.client = client; }

    public HotelClient.RoomType roomType(Long id, String authorization) {
        return call(() -> client.roomType(id, authorization));
    }
    public List<HotelClient.Room> activeRooms(Long id, String authorization) {
        return call(() -> client.activeRooms(id, authorization));
    }
    // Fallback: a failed, slow or blocked (circuit open) call becomes a clear error
    private <T> T call(Supplier<T> request) {
        try {
            return request.get();
        } catch (RuntimeException ex) {
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof FeignException.NotFound) {
                    throw new Errors.NotFound("Room type not found");
                }
            }
            throw new Errors.Unavailable("Hotel service is unavailable, please try again");
        }
    }
}