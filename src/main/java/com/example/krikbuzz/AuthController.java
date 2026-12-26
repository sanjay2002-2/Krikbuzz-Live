package com.example.krikbuzz;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record Signup(@Email @NotBlank String email, @Size(min = 6, max = 72) @NotNull String password, @NotBlank String name) {}
    record Login(@NotBlank String email, @NotBlank String password) {}

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.jwt = jwt;
    }

    @PostMapping("/signup")
    public Map<String, Object> signup(@Valid @RequestBody Signup body) {
        String email = body.email().trim().toLowerCase();
        if (users.findByEmail(email).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        User u = new User();
        u.email = email;
        u.name = body.name();
        u.passwordHash = encoder.encode(body.password());
        return reply(users.save(u)); // role is always "fan" here
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody Login body) {
        User u = users.findByEmail(body.email().trim().toLowerCase())
                .filter(x -> encoder.matches(body.password(), x.passwordHash))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return reply(u);
    }

    private Map<String, Object> reply(User u) {
        return Map.of("token", jwt.create(u),
                "user", Map.of("id", u.id, "email", u.email, "name", u.name, "role", u.role));
    }
}
