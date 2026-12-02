package com.runquest.runquest_backend.dto;

public class LoginResponse {
    private String token;
    private PlayerResponse player;


    public LoginResponse(String token, PlayerResponse player){
        this.token = token;
        this.player = player;
    }

    public String getToken() {
        return token;
    }

    public PlayerResponse getPlayer() {
        return player;
    }
}
