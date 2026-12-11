
package com.fire.firesimulator.controller;

import com.fire.firesimulator.model.User;
import com.fire.firesimulator.service.AuthService;
import com.fire.firesimulator.dto.UserResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthApi {

    private final AuthService authService;

    public AuthApi(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return UserResponse.from(authService.register(
                request.username(),
                request.password(),
                request.email()
        ));
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody LoginRequest request) {
        return UserResponse.from(authService.login(
                request.username(),
                request.password()
        ));
    }

    @PostMapping("/guest")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse guest() {
        return UserResponse.from(authService.createGuest());
    }

    public record RegisterRequest(
            @NotBlank String username,
            @Size(min = 8) String password,
            @Email String email
    ) {}

    public record LoginRequest(
            String username,
            String password
    ) {}
}
