package com.runquest.runquest_backend.service;

import com.runquest.runquest_backend.dto.*;
import com.runquest.runquest_backend.entity.Player;
import com.runquest.runquest_backend.entity.Run;
import com.runquest.runquest_backend.exceptions.EmailAlreadyExistsException;
import com.runquest.runquest_backend.exceptions.PlayerNotFoundException;
import com.runquest.runquest_backend.mapper.PlayerMapper;
import com.runquest.runquest_backend.repository.PlayerRepository;
import com.runquest.runquest_backend.repository.RunRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final RunRepository runRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PlayerMapper playerMapper;

    public PlayerService(
            PlayerRepository playerRepository,
            RunRepository runRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            PlayerMapper playerMapper) {

        this.playerRepository = playerRepository;
        this.runRepository = runRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.playerMapper = playerMapper;
    }

    public PlayerResponse createPlayer(PlayerRequest request) {

        if (playerRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email já cadastrado");
        }

        Player player = new Player();

        player.setNickname(request.getNickname());
        player.setEmail(request.getEmail());
        player.setPassword(passwordEncoder.encode(request.getPassword()));

        Player savedPlayer = playerRepository.save(player);

        return playerMapper.toResponse(savedPlayer);
    }

    public PlayerResponse findPlayer(Long id) {
        Player player = findPlayerEntity(id);

        return playerMapper.toResponse(player);
    }

    public void deletePlayer(Long id) {
        playerRepository.deleteById(id);
    }

    public PlayerResponse changePlayer(
            Long id,
            PlayerUpdateRequest updatedPlayer) {

        Player player = findPlayerEntity(id);

        if (!updatedPlayer.getEmail().equals(player.getEmail())
                && playerRepository.existsByEmail(updatedPlayer.getEmail())) {

            throw new EmailAlreadyExistsException("Email já cadastrado");
        }

        player.setNickname(updatedPlayer.getNickname());
        player.setEmail(updatedPlayer.getEmail());

        Player savedPlayer = playerRepository.save(player);

        return playerMapper.toResponse(savedPlayer);
    }

    @Transactional
    public PlayerResponse completeRun(Long playerId, RunRequest request) {

        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(
                        "Player não encontrado"
                ));

        Run run = new Run();

        run.setDistanceMeters(request.getDistanceMeters());
        run.setDurationSeconds(request.getDurationSeconds());
        run.setCreatedAt(LocalDateTime.now());
        run.setPlayer(player);

        runRepository.save(run);

        long xpGanho = request.getDistanceMeters() / 100;
        long novoXp = player.getXp() + xpGanho;
        int level = player.getLevel();

        while (novoXp >= 100) {
            novoXp -= 100;
            level++;
        }

        player.setXp(novoXp);
        player.setLevel(level);

        Player savedPlayer = playerRepository.save(player);

        return playerMapper.toResponse(savedPlayer);
    }

    public List<RunResponse> getRunsByPlayerId(Long playerId) {

        List<Run> runs = runRepository.findByPlayer_Id(playerId);

        return runs.stream()
                .map(run -> new RunResponse(
                        run.getId(),
                        run.getDistanceMeters(),
                        run.getDurationSeconds(),
                        run.getCreatedAt()
                ))
                .toList();
    }

    public LoginResponse login(String email, String password) {

        Player player = playerRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException(
                        "Email ou senha inválidos"
                ));

        if (!passwordEncoder.matches(password, player.getPassword())) {
            throw new BadCredentialsException("Email ou senha inválidos");
        }

        String token = jwtService.generateToken(player);

        PlayerResponse playerResponse = playerMapper.toResponse(player);

        return new LoginResponse(token, playerResponse);
    }

    private Player findPlayerEntity(Long id) {

        return playerRepository.findById(id)
                .orElseThrow(() -> new PlayerNotFoundException(
                        "Jogador não encontrado"
                ));
    }
}