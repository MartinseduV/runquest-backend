package com.runquest.runquest_backend.controller;

import com.runquest.runquest_backend.dto.PlayerResponse;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.MediaType;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.springframework.security.oauth2.jwt.BadJwtException;
import static org.mockito.Mockito.when;
import com.runquest.runquest_backend.config.SecurityConfig;
import com.runquest.runquest_backend.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlayerController.class)
@Import(SecurityConfig.class)
public class PlayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlayerService playerService;

    @MockitoBean
    private JwtDecoder jwtDecoder;


    @Test
    void shouldRejectRequestWithoutToken() throws Exception{
        mockMvc.perform(get("/players/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidToken() throws Exception{
        when(jwtDecoder.decode("invalid-token"))
                .thenThrow(new BadJwtException("Invalid token"));

        mockMvc.perform(get("/players/1")
                .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

    }

    @Test
    void shouldRejectAccessToAnotherPlayer() throws Exception {
        Jwt jwt = Jwt.withTokenValue("valid-token")
                .header("alg", "HS256")
                .subject("2")
                .build();

        when(jwtDecoder.decode("valid-token")).thenReturn(jwt);

        mockMvc.perform(get("/players/1")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(playerService);
    }

    @Test
    void shouldAllowAccessToOwnProfile() throws Exception {
        Jwt jwt = Jwt.withTokenValue("valid-token")
                .header("alg", "HS256")
                .subject("1")
                .build();

        when(jwtDecoder.decode("valid-token")).thenReturn(jwt);

        PlayerResponse player = new PlayerResponse(
                1L, "Atlas", "atlas@runquest.com", 0L, 0L, 1
        );

        when(playerService.findPlayer(1L)).thenReturn(player);

        mockMvc.perform(get("/players/1")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("Atlas"))
                .andExpect(jsonPath("$.id").value(1));

        verify(playerService).findPlayer(1L);
    }

    @Test
    void shouldRejectInvalidRegistration() throws Exception {
        mockMvc.perform(post("/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nickname": "",
                                "email": "invalid-email",
                                "password": "123"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(playerService);
    }




}
