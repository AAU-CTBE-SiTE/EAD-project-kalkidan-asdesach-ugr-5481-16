package et.edu.aau.hotel.auth;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
class AuthServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final AuthService service =
            new AuthService(users, new BCryptPasswordEncoder(), mock(JwtEncoder.class), 60);

    @Test
    void registerCreatesGuest() {
        when(users.save(any(UserAccount.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.register(new Dtos.RegisterRequest("A@Test.com", "Password123", "Abebe"));
        assertEquals(Role.GUEST, result.role());
        assertEquals("a@test.com", result.email());
    }

    @Test
    void unknownEmailCannotLogIn() {
        when(users.findByEmail("x@test.com")).thenReturn(Optional.empty());
        assertThrows(Errors.BadLogin.class,
                () -> service.login(new Dtos.LoginRequest("x@test.com", "Password123")));
    }
}