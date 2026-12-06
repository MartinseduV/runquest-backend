package com.runquest.runquest_backend.controller;

import com.runquest.runquest_backend.dto.*;
import com.runquest.runquest_backend.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @PostMapping
    public PlayerResponse create(
            @RequestBody @Valid PlayerRequest player) {

        return playerService.createPlayer(player);
    }

    @GetMapping("/{id}")
    public PlayerResponse findPlayer(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        validateOwnership(id, jwt);

        return playerService.findPlayer(id);
    }

    @DeleteMapping("/{id}")
    public void deletePlayer(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        validateOwnership(id, jwt);

        playerService.deletePlayer(id);
    }

    @PutMapping("/{id}")
    public PlayerResponse changePlayer(
            @PathVariable Long id,
            @RequestBody @Valid PlayerUpdateRequest updatedPlayer,
            @AuthenticationPrincipal Jwt jwt) {

        validateOwnership(id, jwt);

        return playerService.changePlayer(id, updatedPlayer);
    }

    @PostMapping("/{id}/runs")
    public PlayerResponse completeRun(
            @PathVariable Long id,
            @Valid @RequestBody RunRequest runRequest,
            @AuthenticationPrincipal Jwt jwt) {

        validateOwnership(id, jwt);

        return playerService.completeRun(id, runRequest);
    }

    @GetMapping("/{id}/runs")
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