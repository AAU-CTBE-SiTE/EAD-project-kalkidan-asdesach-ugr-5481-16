package et.edu.aau.hotel.booking;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
@Testcontainers
@AutoConfigureMockMvc
@SpringBootTest(properties = {"spring.cloud.config.enabled=false", "eureka.client.enabled=false"})
class BookingFlowIntegrationTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");
    @Autowired MockMvc mvc;
    @Autowired BookingRepository bookings;
    @Autowired HistoryRepository history;
    @MockitoBean HotelClient hotel;
    @MockitoBean JwtDecoder decoder;

    @BeforeEach
    void setUp() {
        history.deleteAll();
        bookings.deleteAll();
        when(hotel.roomType(eq(1L), anyString()))
                .thenReturn(new HotelClient.RoomType(1L, "Suite", 2, new BigDecimal("1000"), true));
        when(hotel.activeRooms(eq(1L), anyString()))
                .thenReturn(List.of(new HotelClient.Room(10L, "101"), new HotelClient.Room(11L, "102")));
    }

    private JwtRequestPostProcessor user(String id, String role) {
        return jwt().jwt(j -> j.subject(id).claim("name", "User " + id).claim("roles", List.of(role)));
    }

    private String request() {
        LocalDate in = LocalDate.now().plusDays(10);
        return "{\"roomTypeId\":1,\"checkIn\":\"" + in + "\",\"checkOut\":\"" + in.plusDays(2) + "\",\"guests\":2}";
    }

    private void book(int expected) throws Exception {
        mvc.perform(post("/bookings").with(user("1", "GUEST"))
                        .contentType(MediaType.APPLICATION_JSON).content(request()))
                .andExpect(status().is(expected));
    }

    @Test
    void booksEachRoomOnceAndEnforcesOwnership() throws Exception {
        book(201);
        book(201);
        book(409);
        Long id = bookings.findAll().getFirst().getId();
        mvc.perform(get("/bookings/" + id).with(user("2", "GUEST"))).andExpect(status().isNotFound());
        mvc.perform(get("/bookings").with(user("2", "GUEST"))).andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(post("/bookings/" + id + "/confirm").with(user("3", "RECEPTIONIST")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMED"));
        mvc.perform(post("/bookings/" + id + "/check-out").with(user("3", "RECEPTIONIST")))
                .andExpect(status().isConflict());
    }

    @Test
    void hotelFailureGives503() throws Exception {
        when(hotel.roomType(eq(1L), anyString())).thenThrow(new RuntimeException("down"));
        book(503);
    }
}