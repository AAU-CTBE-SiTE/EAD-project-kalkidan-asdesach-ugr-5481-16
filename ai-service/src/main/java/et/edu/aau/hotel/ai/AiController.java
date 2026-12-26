package et.edu.aau.hotel.ai;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/ai")
public class AiController {
    public record ChatRequest(@NotBlank @Size(max = 500) String message) { }
    private final AiService service;
    public AiController(AiService service) { this.service = service; }

    @PostMapping("/chat")
    public AiService.Reply chat(@Valid @RequestBody ChatRequest request, @AuthenticationPrincipal Jwt jwt) {
        return service.ask(request.message(), "Bearer " + jwt.getTokenValue(), Long.valueOf(jwt.getSubject()));
    }
}