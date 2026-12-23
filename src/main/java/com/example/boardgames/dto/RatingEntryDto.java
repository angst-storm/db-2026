package com.example.boardgames.dto;

public record RatingEntryDto(Long playerId, String playerName, long score, long rank) {
}
