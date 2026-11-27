package com.example.boardgames.dto;

import com.example.boardgames.entity.GameSession;
import java.time.LocalDateTime;

public record GameSessionDto(Long id, Long gameId, String gameTitle, LocalDateTime playedAt) {

    public static GameSessionDto from(GameSession s) {
        return new GameSessionDto(s.getId(), s.getGame().getId(), s.getGame().getTitle(), s.getPlayedAt());
    }
}
