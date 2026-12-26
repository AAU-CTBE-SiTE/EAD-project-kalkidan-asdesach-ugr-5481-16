package et.edu.aau.hotel.ai;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

// One object per request. The user's token and id come from the server, never from the model.
public class HotelTools {
    public record Card(String type, Object data) { }
    private final HotelClient hotel;
    private final BookingClient bookings;
    private final String authorization;
    private final Long userId;
    final List<String> used = new CopyOnWriteArrayList<>();
    final List<Card> cards = new CopyOnWriteArrayList<>();

    public HotelTools(HotelClient hotel, BookingClient bookings, String authorization, Long userId) {
        this.hotel = hotel;
        this.bookings = bookings;
        this.authorization = authorization;
        this.userId = userId;
    }

    @Tool(description = "List all room types with id, price per night in ETB, capacity and amenities")
    public Object getRoomTypes() {
        return run("getRoomTypes", () -> {
            List<HotelClient.RoomType> types = hotel.roomTypes(authorization).content();
            types.forEach(type -> cards.add(new Card("roomType", type)));
            return types;
        });
    }

    @Tool(description = "Get one room type by its id")
    public Object getRoomTypeDetails(@ToolParam(description = "room type id") Long roomTypeId) {
        return run("getRoomTypeDetails", () -> {
            HotelClient.RoomType type = hotel.roomType(roomTypeId, authorization);
            cards.add(new Card("roomType", type));
            return type;
        });
    }

    @Tool(description = "Find room types that have free rooms between two dates")
    public Object searchAvailableRooms(
            @ToolParam(description = "check-in date, YYYY-MM-DD") String checkIn,
            @ToolParam(description = "check-out date, YYYY-MM-DD") String checkOut,
            @ToolParam(description = "number of guests") Integer guests) {
        return run("searchAvailableRooms", () -> {
            List<BookingClient.Availability> free = new ArrayList<>();
            for (HotelClient.RoomType type : hotel.roomTypes(authorization).content()) {
                if (guests != null && type.capacity() < guests) {
                    continue;
                }
                var result = bookings.availability(type.id(), checkIn, checkOut, authorization);
                if (result.availableRooms() > 0) {
                    free.add(result);
                    cards.add(new Card("availability", result));
                }
            }
            return free;
        });
    }

    @Tool(description = "List the bookings of the signed-in user")
    public Object getMyBookings() {
        return run("getMyBookings", () -> {
            var mine = bookings.bookings(authorization).content().stream()
                    .filter(b -> userId.equals(b.guestId())).toList();
            mine.forEach(b -> cards.add(new Card("booking", b)));
            return mine;
        });
    }

    @Tool(description = "Get one booking of the signed-in user by its numeric id")
    public Object getBookingDetails(@ToolParam(description = "booking id") Long bookingId) {
        return run("getBookingDetails", () -> {
            var booking = bookings.booking(bookingId, authorization).booking();
            if (!userId.equals(booking.guestId())) {
                return Map.of("error", "Booking not found");
            }
            cards.add(new Card("booking", booking));
            return booking;
        });
    }

    // Fallback: a failed call is reported to the model instead of crashing the chat
    private Object run(String name, Supplier<Object> call) {
        used.add(name);
        try {
            return call.get();
        } catch (RuntimeException ex) {
            return Map.of("error", "The data could not be loaded. Check the dates and try again.");
        }
    }
}