package com.runquest.runquest_backend.service;

import com.runquest.runquest_backend.dto.LoginResponse;
import com.runquest.runquest_backend.dto.PlayerRequest;
import com.runquest.runquest_backend.dto.PlayerResponse;
import com.runquest.runquest_backend.dto.RunRequest;
import com.runquest.runquest_backend.entity.Player;
import com.runquest.runquest_backend.entity.Run;
import com.runquest.runquest_backend.exceptions.EmailAlreadyExistsException;
import com.runquest.runquest_backend.exceptions.PlayerNotFoundException;
import com.runquest.runquest_backend.mapper.PlayerMapper;
import com.runquest.runquest_backend.repository.PlayerRepository;
import com.runquest.runquest_backend.repository.RunRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class PlayerServiceTest {
    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private RunRepository runRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Spy
    PlayerMapper mapper = new PlayerMapper();

    @InjectMocks
    private PlayerService playerService;






    @Test
    void shouldCompleteAndGiveXp(){

        Player player = new Player();
        player.setId(1L);
        player.setLevel(1);
        player.setXp(0L);

        RunRequest request = new RunRequest();
        request.setDistanceMeters(5000L);
        request.setDurationSeconds(1800L);


        when(playerRepository.findById(1L))
                .thenReturn(Optional.of(player));


        when(playerRepository.save(any(Player.class)))
                .thenReturn(player);

        PlayerResponse result = playerService.completeRun(1L, request);

        assertEquals(50L, result.getXp());
        assertEquals(1, result.getLevel());
        verify(runRepository).save(any(Run.class));
        verify(playerRepository).save(player);
    }

    @Test
    void shouldThrowExceptionWhenPlayerDoesNotExist(){
        RunRequest request = new RunRequest();
        request.setDistanceMeters(5000L);
        request.setDurationSeconds(1800L);

        when(playerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                PlayerNotFoundException.class,
                () -> playerService.completeRun(999L, request)
        );

        verify(runRepository, never()).save(any(Run.class));
        verify(playerRepository, never()).save(any(Player.class));


    }

    @Test
    void shouldCreatePlayerSuccessfully() {

        PlayerRequest request = new PlayerRequest();
        request.setNickname("Atlas");
        request.setEmail("atlas@runquest.com");
        request.setPassword("Atlas123456");

        when(playerRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode(request.getPassword()))
                .thenReturn("hashedPassword");

        when(playerRepository.save(any(Player.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        playerService.createPlayer(request);

        ArgumentCaptor<Player> captor =
                ArgumentCaptor.forClass(Player.class);

        verify(playerRepository).save(captor.capture());

        Player savedPlayer = captor.getValue();

        assertEquals("Atlas", savedPlayer.getNickname());
        assertEquals("atlas@runquest.com", savedPlayer.getEmail());
        assertEquals("hashedPassword", savedPlayer.getPassword());
        assertEquals(1, savedPlayer.getLevel());
        assertEquals(0L, savedPlayer.getXp());
        assertEquals(0L, savedPlayer.getGold());

        verify(passwordEncoder).encode(request.getPassword());
    }

    @Test
    void shouldRejectDuplicateEmail() {

        PlayerRequest request = new PlayerRequest();
        request.setNickname("Atlas");
        request.setEmail("atlas@runquest.com");
        request.setPassword("Atlas123456");

        when(playerRepository.existsByEmail(request.getEmail()))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> playerService.createPlayer(request)
        );

        verify(playerRepository, never())
                .save(any(Player.class));

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldLoginSuccessfully() {

        Player player = new Player();
        player.setNickname("Atlas");
        player.setEmail("atlas@runquest.com");
        player.setPassword("hashedPassword");

        when(playerRepository.findByEmail("atlas@runquest.com"))
                .thenReturn(Optional.of(player));

        when(passwordEncoder.matches("Atlas123", "hashedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken(player))
                .thenReturn("fake-token");

        LoginResponse response = playerService.login(
                "atlas@runquest.com",
                "Atlas123"
        );

        assertEquals("fake-token", response.getToken());
        assertEquals("Atlas", response.getPlayer().getNickname());
        assertEquals("atlas@runquest.com", response.getPlayer().getEmail());
    }

    @Test
    void shouldRejectInvalidPassword() {
        Player player = new Player();
        player.setEmail("atlas@runquest.com");
        player.setPassword("hashedPassword");

        when(playerRepository.findByEmail("atlas@runquest.com"))
                .thenReturn(Optional.of(player));

        when(passwordEncoder.matches("senhaErrada", "hashedPassword"))
                .thenReturn(false);

        assertThrows(
                BadCredentialsException.class,
                () -> playerService.login("atlas@runquest.com", "senhaErrada")
        );

        verifyNoInteractions(jwtService);
    }

    @Test
    void shouldRejectUnknownEmail() {
        when(playerRepository.findByEmail("inexistente@runquest.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                BadCredentialsException.class,
                () -> playerService.login("inexistente@runquest.com", "Atlas123")
        );

        verifyNoInteractions(passwordEncoder, jwtService);
    }


}
