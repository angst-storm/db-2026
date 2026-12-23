package com.example.boardgames.service;

import com.example.boardgames.dto.GameDto;
import com.example.boardgames.dto.RulebookDto;
import com.example.boardgames.entity.Game;
import com.example.boardgames.entity.Rulebook;
import com.example.boardgames.repository.GameRepository;
import com.example.boardgames.repository.RulebookRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final RulebookRepository rulebookRepository;

    public GameService(GameRepository gameRepository, RulebookRepository rulebookRepository) {
        this.gameRepository = gameRepository;
        this.rulebookRepository = rulebookRepository;
    }

    @Transactional(readOnly = true)
    public List<GameDto> findAll() {
        return gameRepository.findAll().stream()
                .map(GameDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<GameDto> findByTitle(String title) {
        return gameRepository.findByTitle(title)
                .map(GameDto::from);
    }

    @Cacheable(value = "games", key = "#id")
    @Transactional(readOnly = true)
    public Optional<GameDto> findById(Long id) {
        return gameRepository.findById(id)
                .map(GameDto::from);
    }

    @Transactional(readOnly = true)
    public List<RulebookDto> findAllRulebooks() {
        return rulebookRepository.findAll().stream()
                .map(RulebookDto::from)
                .toList();
    }

    @CacheEvict(value = "games", allEntries = true)
    @Transactional
    public RulebookDto createWithRulebook(String title, String rulebookContent) {
        Game game = gameRepository.save(new Game(title));
        Rulebook rulebook = rulebookRepository.save(new Rulebook(game, rulebookContent));
        game.setRulebook(rulebook);
        return RulebookDto.from(rulebook);
    }

    @CacheEvict(value = "games", key = "#id")
    @Transactional
    public GameDto updateTitle(Long id, String title) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Game not found: " + id));
        game.setTitle(title);
        return GameDto.from(game);
    }
}
