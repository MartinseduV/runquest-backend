package com.runquest.runquest_backend.controller;

import com.runquest.runquest_backend.dto.*;
import com.runquest.runquest_backend.service.PlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Tag(
        name = "Players",
        description = "Player management and run tracking"
)
@RestController
@RequestMapping("/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }


    @Operation(
            summary = "Register a player",
            description = "creates a new player account."
    )
    @PostMapping
    public PlayerResponse create(
            @RequestBody @Valid PlayerRequest player) {

        return playerService.createPlayer(player);
    }

    @Operation(
            summary = "Get a player profile",
            description = "Retrieves the authenticated player's profile."
    )
    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public PlayerResponse findPlayer(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        validateOwnership(id, jwt);

        return playerService.findPlayer(id);
    }

    @Operation(
            summary = "Delete player account",
            description = "Deletes the authenticated player's account."
    )
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public void deletePlayer(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        validateOwnership(id, jwt);

        playerService.deletePlayer(id);
    }

    @Operation(
            summary = "Update player profile",
            description = "Update the player's nickname and email"
    )
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public PlayerResponse changePlayer(
            @PathVariable Long id,
            @RequestBody @Valid PlayerUpdateRequest updatedPlayer,
            @AuthenticationPrincipal Jwt jwt) {

        validateOwnership(id, jwt);

        return playerService.changePlayer(id, updatedPlayer);
    }

    @Operation(
            summary = "Register a completed run",
            description = "Registers a completed run, awards XP and updates the player's level."
    )
    @PostMapping("/{id}/runs")
    @SecurityRequirement(name = "bearerAuth")
    public PlayerResponse completeRun(
            @PathVariable Long id,
            @Valid @RequestBody RunRequest runRequest,
            @AuthenticationPrincipal Jwt jwt) {

        validateOwnership(id, jwt);

        return playerService.completeRun(id, runRequest);
    }

    @Operation(
            summary = "Get player run history",
            description = "Retrieves the authenticated player's run history."
    )
    @GetMapping("/{id}/runs")
    @SecurityRequirement(name = "bearerAuth")
    public List<RunResponse> getPlayerRuns(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        validateOwnership(id, jwt);

        return playerService.getRunsByPlayerId(id);
    }


    private void validateOwnership(Long id, Jwt jwt) {

        String playerId = String.valueOf(id);

        if (!playerId.equals(jwt.getSubject())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para acessar este jogador"
            );
        }
    }
}