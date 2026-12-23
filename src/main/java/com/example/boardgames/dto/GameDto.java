package com.example.boardgames.dto;

import com.example.boardgames.entity.Game;

public record GameDto(Long id, String title) {

    public static GameDto from(Game g) {
        return new GameDto(g.getId(), g.getTitle());
    }
}
