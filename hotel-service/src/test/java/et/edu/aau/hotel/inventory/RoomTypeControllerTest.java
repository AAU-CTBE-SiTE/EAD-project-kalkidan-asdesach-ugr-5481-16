package et.edu.aau.hotel.inventory;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
@WebMvcTest(controllers = RoomTypeController.class,
        properties = {"spring.cloud.config.enabled=false", "eureka.client.enabled=false"})
class RoomTypeControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean RoomTypeService service;
    @MockitoBean RoomService rooms;
    @Test
    void invalidRequestReturnsFieldErrors() throws Exception {
        mvc.perform(post("/room-types").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"capacity\":0,\"nightlyPrice\":100,\"active\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.capacity").exists());
    }
    @Test
    void missingRoomTypeReturns404() throws Exception {
        when(service.get(99L)).thenThrow(new Errors.NotFound("Room type 99 not found"));
        mvc.perform(get("/room-types/99")).andExpect(status().isNotFound());
    }
}
