package et.edu.aau.hotel.inventory;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
@Testcontainers
@AutoConfigureMockMvc
@SpringBootTest(properties = {"spring.cloud.config.enabled=false", "eureka.client.enabled=false"})
class HotelFlowIntegrationTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");
    @Autowired MockMvc mvc;
    private void create(String path, String json, int expected) throws Exception {
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(expected));
    }
    @Test
    void createsInventoryAndRejectsDuplicateRoom() throws Exception {
        create("/amenities", "{\"name\":\"WiFi\"}", 201);
        create("/room-types", "{\"name\":\"Suite\",\"capacity\":3,\"nightlyPrice\":4500,\"active\":true,\"amenityIds\":[1]}", 201);
        String room = "{\"roomTypeId\":1,\"roomNumber\":\"301\",\"floor\":3,\"operationalStatus\":\"ACTIVE\"}";
        create("/rooms", room, 201);
        create("/rooms", room, 409);
        mvc.perform(get("/room-types?minCapacity=2&maxPrice=5000"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].amenities[0]").value("WiFi"));
        mvc.perform(get("/room-types/1/rooms/active"))
                .andExpect(jsonPath("$[0].roomNumber").value("301"));
    }
}
