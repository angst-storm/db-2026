package com.example.boardgames.service;

import com.example.boardgames.dto.ParticipationDto;
import com.example.boardgames.entity.GameSession;
import com.example.boardgames.entity.Participation;
import com.example.boardgames.entity.Player;
import com.example.boardgames.repository.GameSessionRepository;
import com.example.boardgames.repository.ParticipationRepository;
import com.example.boardgames.ratelimit.RateLimiter;
import com.example.boardgames.rating.RatingService;
import com.example.boardgames.repository.PlayerRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParticipationService {

    private final ParticipationRepository participationRepository;
    private final GameSessionRepository sessionRepository;
    private final PlayerRepository playerRepository;
    private final RateLimiter rateLimiter;
    private final RatingService ratingService;

    @Value("${app.rate-limit.participations-per-minute}")
    private int participationsPerMinute;

    @PersistenceContext
    private EntityManager entityManager;

    public ParticipationService(
            ParticipationRepository participationRepository,
            GameSessionRepository sessionRepository,
            PlayerRepository playerRepository,
            RateLimiter rateLimiter,
            RatingService ratingService
    ) {
        this.participationRepository = participationRepository;
        this.sessionRepository = sessionRepository;
        this.playerRepository = playerRepository;
        this.rateLimiter = rateLimiter;
        this.ratingService = ratingService;
    }

    @Transactional(readOnly = true)
    public List<ParticipationDto> findWinsByPlayerId(Long playerId) {
        return participationRepository.findWinsByPlayerId(playerId).stream()
                .map(ParticipationDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ParticipationDto> search(Long sessionId, Long playerId, Integer minScore, Integer place) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Participation> cq = cb.createQuery(Participation.class);
        Root<Participation> root = cq.from(Participation.class);

        List<Predicate> predicates = new ArrayList<>();
        if (sessionId != null) {
            predicates.add(cb.equal(root.get("id").get("sessionId"), sessionId));
        }
        if (playerId != null) {
            predicates.add(cb.equal(root.get("id").get("playerId"), playerId));
        }
        if (minScore != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("score"), minScore));
        }
        if (place != null) {
            predicates.add(cb.equal(root.get("place"), place));
        }

        if (!predicates.isEmpty()) {
            cq.where(predicates.toArray(Predicate[]::new));
        }

        return entityManager.createQuery(cq).getResultList().stream()
                .map(ParticipationDto::from)
                .toList();
    }

    @Transactional
    public ParticipationDto add(Long sessionId, Long playerId, Integer score, Integer place) {
        rateLimiter.checkLimit(
                "rate:participation:player:" + playerId,
                participationsPerMinute,
                Duration.ofMinutes(1)
        );

        GameSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Session not found: " + sessionId));
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new EntityNotFoundException("Player not found: " + playerId));
        Participation saved = participationRepository.save(new Participation(session, player, score, place));
        ratingService.increment(playerId, score);
        return ParticipationDto.from(saved);
    }
}
