package et.edu.aau.hotel.booking;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
public final class Dtos {
    private Dtos() { }
    public record BookingRequest(@NotNull Long roomTypeId, @NotNull LocalDate checkIn,
            @NotNull LocalDate checkOut, @NotNull @Min(1) Integer guests) { }
    public record Availability(Long roomTypeId, String roomTypeName, long nights,
            BigDecimal nightlyPrice, BigDecimal totalPrice, int availableRooms) { }
    public record BookingResponse(Long id, String reference, Long guestId, String guestName, String roomNumber,
            Long roomTypeId, String roomTypeName, LocalDate checkIn, LocalDate checkOut, int guests,
            BigDecimal nightlyPrice, BigDecimal totalPrice, BookingStatus status) {
        static BookingResponse from(Booking b) {
            return new BookingResponse(b.getId(), b.getReference(), b.getGuestId(), b.getGuestName(),
                    b.getRoomNumber(), b.getRoomTypeId(), b.getRoomTypeName(), b.getCheckIn(), b.getCheckOut(),
                    b.getGuests(), b.getNightlyPrice(), b.getTotalPrice(), b.getStatus());
        }
    }
    public record HistoryEntry(BookingStatus status, Long changedBy, Instant changedAt) { }
    public record BookingDetail(BookingResponse booking, List<HistoryEntry> history) { }
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
        static <T> PageResponse<T> from(Page<T> p) {
            return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(),
                    p.getTotalElements(), p.getTotalPages());
        }
    }
}