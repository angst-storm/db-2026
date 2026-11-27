package com.example.boardgames.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ParticipationId implements Serializable {

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "player_id")
    private Long playerId;

    public ParticipationId() {
    }

    public ParticipationId(Long sessionId, Long playerId) {
        this.sessionId = sessionId;
        this.playerId = playerId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Long playerId) {
        this.playerId = playerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ParticipationId that)) {
            return false;
        }
        return Objects.equals(sessionId, that.sessionId)
                && Objects.equals(playerId, that.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sessionId, playerId);
    }
}
