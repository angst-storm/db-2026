package com.example.boardgames.controller;

import com.example.boardgames.dto.GameSessionDto;
import com.example.boardgames.service.GameSessionService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sessions")
public class GameSessionController {

    private final GameSessionService sessionService;

    public GameSessionController(GameSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public List<GameSessionDto> findAll() {
        return sessionService.findAll();
    }

    @GetMapping("/by-game")
    public List<GameSessionDto> findByGameTitle(@RequestParam String title) {
        return sessionService.findByGameTitle(title);
    }

    @PostMapping
    public GameSessionDto create(@RequestParam Long gameId) {
        return sessionService.create(gameId);
    }
}
