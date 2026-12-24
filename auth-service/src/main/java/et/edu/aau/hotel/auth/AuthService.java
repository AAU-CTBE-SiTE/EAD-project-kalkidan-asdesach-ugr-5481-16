package et.edu.aau.hotel.auth;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwtEncoder;
    private final long minutes;

    public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder jwtEncoder,
            @Value("${app.jwt.minutes:60}") long minutes) {
        this.users = users;
        this.passwords = passwords;
        this.jwtEncoder = jwtEncoder;
        this.minutes = minutes;
    }

    @Transactional
    public Dtos.UserResponse register(Dtos.RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new Errors.Conflict("Email is already registered");
        }
        UserAccount user = new UserAccount(email, passwords.encode(request.password()),
                request.fullName().trim(), Role.GUEST);
        return Dtos.UserResponse.from(users.save(user));
    }

    @Transactional(readOnly = true)
    public Dtos.TokenResponse login(Dtos.LoginRequest request) {
        UserAccount user = users.findByEmail(normalize(request.email()))
                .filter(u -> passwords.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(Errors.BadLogin::new);
        Instant now = Instant.now();
        Duration life = Duration.ofMinutes(minutes);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("hotel-auth")
                .subject(String.valueOf(user.getId()))
                .issuedAt(now)
                .expiresAt(now.plus(life))
                .claim("roles", List.of(user.getRole().name()))
                .claim("name", user.getFullName())
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Dtos.TokenResponse(token, life.toSeconds(), Dtos.UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public Dtos.UserResponse find(Long id) {
        return users.findById(id).map(Dtos.UserResponse::from)
                .orElseThrow(() -> new Errors.NotFound("User not found"));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}