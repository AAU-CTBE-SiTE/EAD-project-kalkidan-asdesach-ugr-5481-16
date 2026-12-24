package et.edu.aau.hotel.inventory;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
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
    static final KeyPair KEYS = newKeys();
    @Autowired MockMvc mvc;

    private static KeyPair newKeys() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @DynamicPropertySource
    static void publicKey(DynamicPropertyRegistry registry) {
        registry.add("app.jwt.public-key",
                () -> Base64.getEncoder().encodeToString(KEYS.getPublic().getEncoded()));
    }

    private static String bearer(String role, String issuer, Instant issuedAt) {
        RSAKey key = new RSAKey.Builder((RSAPublicKey) KEYS.getPublic()).privateKey(KEYS.getPrivate()).build();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer).subject("1")
                .issuedAt(issuedAt).expiresAt(issuedAt.plusSeconds(3600))
                .claim("roles", List.of(role)).build();
        return "Bearer " + new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)))
                .encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(), claims))
                .getTokenValue();
    }

    private static String bearer(String role) {
        return bearer(role, "hotel-auth", Instant.now());
    }

    private void create(String path, String json, int expected) throws Exception {
        mvc.perform(post(path).header("Authorization", bearer("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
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
        mvc.perform(get("/room-types/1/rooms/active").header("Authorization", bearer("GUEST")))
                .andExpect(jsonPath("$[0].roomNumber").value("301"));
    }

    @Test
    void enforcesTokensAndRoles() throws Exception {
        mvc.perform(get("/amenities")).andExpect(status().isOk());
        mvc.perform(get("/rooms")).andExpect(status().isUnauthorized());
        mvc.perform(get("/rooms").header("Authorization", bearer("GUEST"))).andExpect(status().isForbidden());
        mvc.perform(get("/rooms").header("Authorization", bearer("RECEPTIONIST"))).andExpect(status().isOk());
        mvc.perform(get("/rooms").header("Authorization", bearer("ADMIN", "someone-else", Instant.now())))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/rooms").header("Authorization", bearer("ADMIN", "hotel-auth", Instant.now().minusSeconds(7200))))
                .andExpect(status().isUnauthorized());
    }
}