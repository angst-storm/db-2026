package com.example.boardgames.rating;

import com.example.boardgames.repository.ParticipationRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

@Component
public class RatingService {

    private static final String KEY = "rating:players";

    private final StringRedisTemplate redisTemplate;
    private final ParticipationRepository participationRepository;

    public RatingService(StringRedisTemplate redisTemplate, ParticipationRepository participationRepository) {
        this.redisTemplate = redisTemplate;
        this.participationRepository = participationRepository;
    }

    public void increment(Long playerId, int delta) {
        redisTemplate.opsForZSet().incrementScore(KEY, playerId.toString(), delta);
    }

    public Map<Long, Double> top(int n) {
        Set<ZSetOperations.TypedTuple<String>> tuples =
                redisTemplate.opsForZSet().reverseRangeWithScores(KEY, 0, n - 1);

        Map<Long, Double> result = new LinkedHashMap<>();
        if (tuples != null) {
            for (ZSetOperations.TypedTuple<String> tuple : tuples) {
                result.put(Long.valueOf(tuple.getValue()), tuple.getScore());
            }
        }
        return result;
    }

    public Long rank(Long playerId) {
        return redisTemplate.opsForZSet().reverseRank(KEY, playerId.toString());
    }

    public Double score(Long playerId) {
        return redisTemplate.opsForZSet().score(KEY, playerId.toString());
    }

    @EventListener(ApplicationReadyEvent.class)
    public void rebuild() {
        redisTemplate.delete(KEY);
        for (Object[] row : participationRepository.sumScoresByPlayer()) {
            Long playerId = (Long) row[0];
            Number sum = (Number) row[1];
            redisTemplate.opsForZSet().add(KEY, playerId.toString(), sum.doubleValue());
        }
    }
}
