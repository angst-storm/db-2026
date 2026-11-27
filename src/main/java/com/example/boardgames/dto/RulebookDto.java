package com.example.boardgames.dto;

import com.example.boardgames.entity.Rulebook;

public record RulebookDto(Long id, Long gameId, String gameTitle, String content) {

    public static RulebookDto from(Rulebook r) {
        return new RulebookDto(r.getId(), r.getGame().getId(), r.getGame().getTitle(), r.getContent());
    }
}
