package com.runquest.runquest_backend.controller;
import com.runquest.runquest_backend.dto.LoginRequest;
import com.runquest.runquest_backend.dto.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.runquest.runquest_backend.service.PlayerService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Authentication",
        description = "Player authentication and JWT token generation"
)
@RestController
@RequestMapping ("/auth")
public class AuthController {
        private final PlayerService playerService;


    public AuthController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @Operation(
            summary = "Authenticate a player",
            description = "Authenticates a player and return JWT acess token."
    )
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        return playerService.login(
                request.getEmail(),
                request.getPassword()
        );
    }
}
