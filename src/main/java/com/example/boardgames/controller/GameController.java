package com.example.boardgames.controller;

import com.example.boardgames.dto.GameDto;
import com.example.boardgames.dto.RulebookDto;
import com.example.boardgames.service.GameService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public List<GameDto> findAll() {
        return gameService.findAll();
    }

    @GetMapping("/by-title")
    public ResponseEntity<GameDto> findByTitle(@RequestParam String title) {
        return ResponseEntity.of(gameService.findByTitle(title));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GameDto> findById(@PathVariable Long id) {
        return ResponseEntity.of(gameService.findById(id));
    }

    @GetMapping("/rulebooks")
    public List<RulebookDto> findAllRulebooks() {
        return gameService.findAllRulebooks();
    }

    @PostMapping
    public RulebookDto create(@RequestParam String title, @RequestParam String rulebookContent) {
        return gameService.createWithRulebook(title, rulebookContent);
    }

    @PutMapping("/{id}")
    public GameDto updateTitle(@PathVariable Long id, @RequestParam String title) {
        return gameService.updateTitle(id, title);
    }
}
