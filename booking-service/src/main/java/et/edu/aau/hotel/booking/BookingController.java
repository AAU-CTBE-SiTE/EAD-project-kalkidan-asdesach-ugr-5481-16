package et.edu.aau.hotel.booking;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service = service; }

    @GetMapping("/availability")
    public Dtos.Availability availability(@RequestParam("roomTypeId") Long roomTypeId,
            @RequestParam("checkIn") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("checkOut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @AuthenticationPrincipal Jwt jwt) {
        return service.availability(roomTypeId, checkIn, checkOut, Caller.from(jwt));
    }
    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public Dtos.BookingResponse create(@Valid @RequestBody Dtos.BookingRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return service.create(request, Caller.from(jwt));
    }
    @GetMapping("/bookings")
    public Dtos.PageResponse<Dtos.BookingResponse> list(
            @RequestParam(name = "status", required = false) BookingStatus status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal Jwt jwt) {
        return service.list(status, pageable, Caller.from(jwt));
    }
    @GetMapping("/bookings/{id}")
    public Dtos.BookingDetail get(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.get(id, Caller.from(jwt));
    }
    @PostMapping("/bookings/{id}/confirm")
    public Dtos.BookingResponse confirm(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.confirm(id, Caller.from(jwt));
    }
    @PostMapping("/bookings/{id}/check-in")
    public Dtos.BookingResponse checkIn(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.checkIn(id, Caller.from(jwt));
    }
    @PostMapping("/bookings/{id}/check-out")
    public Dtos.BookingResponse checkOut(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.checkOut(id, Caller.from(jwt));
    }
    @PostMapping("/bookings/{id}/cancel")
    public Dtos.BookingResponse cancel(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.cancel(id, Caller.from(jwt));
    }
    @PostMapping("/bookings/{id}/no-show")
    public Dtos.BookingResponse noShow(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.noShow(id, Caller.from(jwt));
    }
}