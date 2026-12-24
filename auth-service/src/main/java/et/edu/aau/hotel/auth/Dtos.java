package et.edu.aau.hotel.auth;
import jakarta.validation.constraints.*;
public final class Dtos {
    private Dtos() { }
    public record RegisterRequest(
            @NotBlank @Email @Size(max = 120) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank @Size(max = 100) String fullName) { }
    public record LoginRequest(@NotBlank String email, @NotBlank String password) { }
    public record UserResponse(Long id, String email, String fullName, Role role) {
        static UserResponse from(UserAccount u) {
            return new UserResponse(u.getId(), u.getEmail(), u.getFullName(), u.getRole());
        }
    }
    public record TokenResponse(String token, long expiresInSeconds, UserResponse user) { }
}