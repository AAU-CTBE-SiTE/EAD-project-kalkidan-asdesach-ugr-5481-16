package et.edu.aau.hotel.booking;
import java.util.List;
import org.springframework.security.oauth2.jwt.Jwt;
public record Caller(Long id, String name, List<String> roles, String authorization) {
    static Caller from(Jwt jwt) {
        String name = jwt.getClaimAsString("name");
        List<String> roles = jwt.getClaimAsStringList("roles");
        return new Caller(Long.valueOf(jwt.getSubject()), name == null ? "Guest" : name,
                roles == null ? List.of() : roles, "Bearer " + jwt.getTokenValue());
    }
    boolean staff() { return roles.contains("ADMIN") || roles.contains("RECEPTIONIST"); }
}