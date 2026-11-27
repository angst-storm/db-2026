package com.example.boardgames.controller;

import com.example.boardgames.dto.ParticipationDto;
import com.example.boardgames.service.ParticipationService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/participations")
public class ParticipationController {

    private final ParticipationService participationService;

    public ParticipationController(ParticipationService participationService) {
        this.participationService = participationService;
    }

    @GetMapping("/search")
    public List<ParticipationDto> search(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) Long playerId,
            @RequestParam(required = false) Integer minScore,
            @RequestParam(required = false) Integer place
    ) {
        return participationService.search(sessionId, playerId, minScore, place);
    }

    @GetMapping("/wins")
    public List<ParticipationDto> findWins(@RequestParam Long playerId) {
        return participationService.findWinsByPlayerId(playerId);
    }

    @PostMapping
    public ParticipationDto add(
            @RequestParam Long sessionId,
            @RequestParam Long playerId,
            @RequestParam Integer score,
            @RequestParam Integer place
    ) {
        return participationService.add(sessionId, playerId, score, place);
    }
}
