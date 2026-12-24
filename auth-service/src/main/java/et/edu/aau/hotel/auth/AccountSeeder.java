package et.edu.aau.hotel.auth;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
@Component
public class AccountSeeder implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final Environment env;
    public AccountSeeder(UserRepository users, PasswordEncoder passwords, Environment env) {
        this.users = users;
        this.passwords = passwords;
        this.env = env;
    }
    @Override
    public void run(ApplicationArguments args) {
        seed("app.admin", "Hotel Admin", Role.ADMIN);
        seed("app.receptionist", "Front Desk", Role.RECEPTIONIST);
    }
    private void seed(String prefix, String name, Role role) {
        String email = env.getProperty(prefix + ".email", "");
        String password = env.getProperty(prefix + ".password", "");
        if (!email.isBlank() && !password.isBlank() && !users.existsByEmail(email)) {
            users.save(new UserAccount(email, passwords.encode(password), name, role));
        }
    }
}