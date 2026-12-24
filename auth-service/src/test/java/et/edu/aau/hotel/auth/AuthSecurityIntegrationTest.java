package et.edu.aau.hotel.auth;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.jayway.jsonpath.JsonPath;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false", "eureka.client.enabled=false",
        "app.admin.email=admin@test.local", "app.admin.password=AdminPass123"})
@AutoConfigureMockMvc
@Testcontainers
class AuthSecurityIntegrationTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @DynamicPropertySource
    static void keys(DynamicPropertyRegistry registry) throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();
        String privateKey = Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded());
        String publicKey = Base64.getEncoder().encodeToString(pair.getPublic().getEncoded());
        registry.add("app.jwt.private-key", () -> privateKey);
        registry.add("app.jwt.public-key", () -> publicKey);
    }

    @Autowired
    MockMvc mvc;

    private org.springframework.test.web.servlet.ResultActions send(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void registerLoginAndProtectedEndpoint() throws Exception {
        String user = "{\"email\":\"guest@test.local\",\"password\":\"Password123\",\"fullName\":\"Guest\",\"role\":\"ADMIN\"}";
        send("/auth/register", user).andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("GUEST"));
        send("/auth/register", user).andExpect(status().isConflict());
        send("/auth/login", "{\"email\":\"guest@test.local\",\"password\":\"wrong-pass\"}")
                .andExpect(status().isUnauthorized());

        String body = send("/auth/login", "{\"email\":\"guest@test.local\",\"password\":\"Password123\"}")
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.token");

        mvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/auth/me").header("Authorization", "Bearer " + token + "x"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("guest@test.local"));
    }

    @Test
    void seededAdminHasAdminRole() throws Exception {
        send("/auth/login", "{\"email\":\"admin@test.local\",\"password\":\"AdminPass123\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.user.role").value("ADMIN"));
    }
}