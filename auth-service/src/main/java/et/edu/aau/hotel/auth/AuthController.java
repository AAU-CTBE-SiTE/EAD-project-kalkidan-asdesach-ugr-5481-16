package et.edu.aau.hotel.auth;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Dtos.UserResponse register(@Valid @RequestBody Dtos.RegisterRequest request) {
        return service.register(request);
    }

    @PostMapping("/login")
    public Dtos.TokenResponse login(@Valid @RequestBody Dtos.LoginRequest request) {
        return service.login(request);
    }

    @GetMapping("/me")
    public Dtos.UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return service.find(Long.valueOf(jwt.getSubject()));
    }
}