package et.edu.aau.hotel.ai;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
@WebMvcTest(controllers = AiController.class,
        properties = {"spring.cloud.config.enabled=false", "eureka.client.enabled=false"})
@Import(SecurityConfig.class)
class AiControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean AiService service;
    @MockitoBean JwtDecoder decoder;

    private void send(String body, boolean signedIn, int expected) throws Exception {
        var request = post("/ai/chat").contentType(MediaType.APPLICATION_JSON).content(body);
        if (signedIn) {
            request.with(jwt().jwt(j -> j.subject("1")));
        }
        mvc.perform(request).andExpect(status().is(expected));
    }
    @Test
    void checksTokenAndInput() throws Exception {
        send("{\"message\":\"hi\"}", false, 401);
        send("{\"message\":\"\"}", true, 400);
        when(service.ask(anyString(), anyString(), anyLong()))
                .thenReturn(new AiService.Reply("Hello", List.of(), List.of()));
        send("{\"message\":\"hi\"}", true, 200);
    }
    @Test
    void modelFailureGives503() throws Exception {
        when(service.ask(anyString(), anyString(), anyLong()))
                .thenThrow(new AiService.Unavailable(new RuntimeException()));
        send("{\"message\":\"hi\"}", true, 503);
    }
}