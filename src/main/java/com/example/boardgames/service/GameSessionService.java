package com.example.boardgames.service;

import com.example.boardgames.dto.GameSessionDto;
import com.example.boardgames.entity.Game;
import com.example.boardgames.entity.GameSession;
import com.example.boardgames.repository.GameRepository;
import com.example.boardgames.repository.GameSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameSessionService {

    private final GameSessionRepository sessionRepository;
    private final GameRepository gameRepository;

    public GameSessionService(GameSessionRepository sessionRepository, GameRepository gameRepository) {
        this.sessionRepository = sessionRepository;
        this.gameRepository = gameRepository;
    }

    @Transactional(readOnly = true)
    public List<GameSessionDto> findAll() {
        return sessionRepository.findAll().stream()
                .map(GameSessionDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GameSessionDto> findByGameTitle(String title) {
        return sessionRepository.findByGameTitle(title).stream()
                .map(GameSessionDto::from)
                .toList();
    }

    @Transactional
    public GameSessionDto create(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new EntityNotFoundException("Game not found: " + gameId));
        GameSession session = sessionRepository.save(new GameSession(game, LocalDateTime.now()));
        return GameSessionDto.from(session);
    }
}
