
package com.fixit.fixit_civic_backend;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    @PostMapping("/check-password")
    public ResponseEntity<?> checkPassword(@RequestBody User user) {
        String email = user.getEmail().trim().toLowerCase();

        return userRepository.findByEmail(email)
            .map(existingUser -> ResponseEntity.ok(
                Map.of(
                    "userFound", true,
                    "passwordMatches", passwordEncoder.matches(
                        user.getPassword(),
                        existingUser.getPassword()
                    )
                )
            ))
            .orElseGet(() -> ResponseEntity.ok(
                Map.of("userFound", false, "passwordMatches", false)
            ));
    }
    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,  JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        if (user.getName() == null || user.getName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "All fields are required."));
        }

        String email = user.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Email is already registered."));
        }

        User newUser = new User();
        newUser.setName(user.getName().trim());
        newUser.setEmail(email);
        newUser.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                    "message", "Registration successful.",
                    "id", savedUser.getId(),
                    "name", savedUser.getName(),
                    "email", savedUser.getEmail()
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        if (user.getEmail() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email and password are required."));
        }

        String email = user.getEmail().trim().toLowerCase();

        return userRepository.findByEmail(email)
                .filter(existingUser ->
                    passwordEncoder.matches(
                        user.getPassword(),
                        existingUser.getPassword()
                    )
                )
                .map(existingUser -> {
                    String token = jwtService.generateToken(
                            existingUser.getEmail()
                    );

                    return ResponseEntity.ok(
                        Map.of(
                            "message", "Login successful.",
                            "id", existingUser.getId(),
                            "name", existingUser.getName(),
                            "email", existingUser.getEmail(),
                            "token", token
                        )
                    );
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password.")));
    }
}
