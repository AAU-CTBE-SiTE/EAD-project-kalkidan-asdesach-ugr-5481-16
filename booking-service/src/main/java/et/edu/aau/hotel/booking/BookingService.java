package et.edu.aau.hotel.booking;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
@Service
public class BookingService {
    private static final List<BookingStatus> ACTIVE =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN);
    private final BookingRepository bookings;
    private final HistoryRepository history;
    private final HotelCatalog hotel;
    private final BookingRules rules;
    private final Clock clock;
    private final TransactionTemplate transaction;

    public BookingService(BookingRepository bookings, HistoryRepository history, HotelCatalog hotel,
            BookingRules rules, Clock clock, TransactionTemplate transaction) {
        this.bookings = bookings;
        this.history = history;
        this.hotel = hotel;
        this.rules = rules;
        this.clock = clock;
        this.transaction = transaction;
    }

    public Dtos.Availability availability(Long typeId, LocalDate in, LocalDate out, Caller caller) {
        long nights = nights(in, out);
        HotelClient.RoomType type = activeType(typeId, caller);
        return new Dtos.Availability(type.id(), type.name(), nights, type.nightlyPrice(),
                type.nightlyPrice().multiply(BigDecimal.valueOf(nights)), freeRooms(typeId, in, out, caller).size());
    }

    public Dtos.BookingResponse create(Dtos.BookingRequest request, Caller caller) {
        long nights = nights(request.checkIn(), request.checkOut());
        HotelClient.RoomType type = activeType(request.roomTypeId(), caller);
        if (request.guests() > type.capacity()) {
            throw new Errors.BadRequest("This room type allows at most " + type.capacity() + " guests");
        }
        HotelClient.Room room = freeRooms(type.id(), request.checkIn(), request.checkOut(), caller).stream()
                .findFirst().orElseThrow(() -> new Errors.Conflict("No room is free for these dates"));
        // the remote calls are finished, so the database transaction stays short
        return transaction.execute(status -> {
            Booking booking = bookings.saveAndFlush(new Booking(
                    "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                    caller.id(), caller.name(), room.id(), room.roomNumber(), type.id(), type.name(),
                    request.checkIn(), request.checkOut(), request.guests(), type.nightlyPrice(),
                    type.nightlyPrice().multiply(BigDecimal.valueOf(nights)), Instant.now(clock)));
            record(booking, caller);
            return Dtos.BookingResponse.from(booking);
        });
    }

    @Transactional(readOnly = true)
    public Dtos.PageResponse<Dtos.BookingResponse> list(BookingStatus status, Pageable pageable, Caller caller) {
        Page<Booking> page;
        if (caller.staff()) {
            page = status == null ? bookings.findAll(pageable) : bookings.findByStatus(status, pageable);
        } else {
            page = status == null ? bookings.findByGuestId(caller.id(), pageable)
                    : bookings.findByGuestIdAndStatus(caller.id(), status, pageable);
        }
        return Dtos.PageResponse.from(page.map(Dtos.BookingResponse::from));
    }

    @Transactional(readOnly = true)
    public Dtos.BookingDetail get(Long id, Caller caller) {
        Booking booking = visible(id, caller);
        List<Dtos.HistoryEntry> entries = history.findByBookingIdOrderById(id).stream()
                .map(h -> new Dtos.HistoryEntry(h.getStatus(), h.getChangedBy(), h.getChangedAt()))
                .toList();
        return new Dtos.BookingDetail(Dtos.BookingResponse.from(booking), entries);
    }

    @Transactional
    public Dtos.BookingResponse confirm(Long id, Caller caller) {
        requireStaff(caller);
        return move(visible(id, caller), BookingStatus.CONFIRMED, caller, BookingStatus.PENDING);
    }

    @Transactional
    public Dtos.BookingResponse checkIn(Long id, Caller caller) {
        requireStaff(caller);
        Booking booking = visible(id, caller);
        LocalDate today = LocalDate.now(clock);
        if (today.isBefore(booking.getCheckIn()) || !today.isBefore(booking.getCheckOut())) {
            throw new Errors.Conflict("Check-in is only possible during the stay dates");
        }
        return move(booking, BookingStatus.CHECKED_IN, caller, BookingStatus.CONFIRMED);
    }

    @Transactional
    public Dtos.BookingResponse checkOut(Long id, Caller caller) {
        requireStaff(caller);
        return move(visible(id, caller), BookingStatus.CHECKED_OUT, caller, BookingStatus.CHECKED_IN);
    }

    @Transactional
    public Dtos.BookingResponse noShow(Long id, Caller caller) {
        requireStaff(caller);
        Booking booking = visible(id, caller);
        if (LocalDate.now(clock).isBefore(booking.getCheckIn())) {
            throw new Errors.Conflict("No-show is only possible from the check-in date");
        }
        return move(booking, BookingStatus.NO_SHOW, caller, BookingStatus.CONFIRMED);
    }

    @Transactional
    public Dtos.BookingResponse cancel(Long id, Caller caller) {
        Booking booking = visible(id, caller);
        if (!caller.staff() && !LocalDate.now(clock).isBefore(booking.getCheckIn())) {
            throw new Errors.Conflict("Guests can cancel only before the check-in date");
        }
        return move(booking, BookingStatus.CANCELLED, caller, BookingStatus.PENDING, BookingStatus.CONFIRMED);
    }

    private Dtos.BookingResponse move(Booking booking, BookingStatus to, Caller caller, BookingStatus... from) {
        if (!List.of(from).contains(booking.getStatus())) {
            throw new Errors.Conflict("Cannot change " + booking.getStatus() + " to " + to);
        }
        booking.setStatus(to);
        record(booking, caller);
        return Dtos.BookingResponse.from(booking);
    }

    private void record(Booking booking, Caller caller) {
        history.save(new StatusHistory(booking.getId(), booking.getStatus(), caller.id(), Instant.now(clock)));
    }

    private Booking visible(Long id, Caller caller) {
        return bookings.findById(id)
                .filter(b -> caller.staff() || b.getGuestId().equals(caller.id()))
                .orElseThrow(() -> new Errors.NotFound("Booking not found"));
    }

    private void requireStaff(Caller caller) {
        if (!caller.staff()) {
            throw new Errors.Forbidden("Only hotel staff can do this");
        }
    }

    private long nights(LocalDate in, LocalDate out) {
        if (in.isBefore(LocalDate.now(clock)) || !out.isAfter(in)) {
            throw new Errors.BadRequest("Check-in cannot be in the past and check-out must be after it");
        }
        long nights = ChronoUnit.DAYS.between(in, out);
        if (nights > rules.maxNights()) {
            throw new Errors.BadRequest("A stay can be at most " + rules.maxNights() + " nights");
        }
        return nights;
    }

    private HotelClient.RoomType activeType(Long id, Caller caller) {
        HotelClient.RoomType type = hotel.roomType(id, caller.authorization());
        if (!type.active()) {
            throw new Errors.Conflict("This room type is not available");
        }
        return type;
    }

    private List<HotelClient.Room> freeRooms(Long typeId, LocalDate in, LocalDate out, Caller caller) {
        List<HotelClient.Room> rooms = hotel.activeRooms(typeId, caller.authorization());
        List<Long> busy = bookings.busyRooms(typeId, in, out, ACTIVE);
        return rooms.stream().filter(r -> !busy.contains(r.id())).toList();
    }
}