package com.runquest.runquest_backend.mapper;

import com.runquest.runquest_backend.dto.PlayerResponse;
import com.runquest.runquest_backend.entity.Player;
import org.springframework.stereotype.Component;

@Component
public class PlayerMapper {

    public PlayerResponse toResponse(Player player){
        return new PlayerResponse(player.getId(), player.getNickname(), player.getEmail(), player.getGold(),
                player.getXp(), player.getLevel());
    }

}
