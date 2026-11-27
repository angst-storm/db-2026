package com.example.boardgames.dto;

import com.example.boardgames.entity.Participation;

public record ParticipationDto(
        Long sessionId,
        Long playerId,
        String playerName,
        String gameTitle,
        Integer score,
        Integer place
) {

    public static ParticipationDto from(Participation p) {
        return new ParticipationDto(
                p.getId().getSessionId(),
                p.getId().getPlayerId(),
                p.getPlayer().getName(),
                p.getSession().getGame().getTitle(),
                p.getScore(),
                p.getPlace()
        );
    }
}
