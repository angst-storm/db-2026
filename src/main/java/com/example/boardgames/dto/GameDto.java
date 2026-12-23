package com.example.boardgames.dto;

import com.example.boardgames.entity.Game;
import java.io.Serializable;

public record GameDto(Long id, String title) implements Serializable {

    public static GameDto from(Game g) {
        return new GameDto(g.getId(), g.getTitle());
    }
}
