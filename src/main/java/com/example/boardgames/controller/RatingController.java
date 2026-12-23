package com.example.boardgames.controller;

import com.example.boardgames.dto.RatingEntryDto;
import com.example.boardgames.entity.Player;
import com.example.boardgames.rating.RatingService;
import com.example.boardgames.repository.PlayerRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;
    private final PlayerRepository playerRepository;

    public RatingController(RatingService ratingService, PlayerRepository playerRepository) {
        this.ratingService = ratingService;
        this.playerRepository = playerRepository;
    }

    @GetMapping("/top")
    public List<RatingEntryDto> top(@RequestParam(defaultValue = "10") int n) {
        Map<Long, Double> top = ratingService.top(n);

        Map<Long, String> names = new HashMap<>();
        for (Player player : playerRepository.findAllById(top.keySet())) {
            names.put(player.getId(), player.getName());
        }

        List<RatingEntryDto> result = new ArrayList<>();
        long rank = 1;
        for (Map.Entry<Long, Double> entry : top.entrySet()) {
            String name = names.getOrDefault(entry.getKey(), "Unknown");
            result.add(new RatingEntryDto(entry.getKey(), name, entry.getValue().longValue(), rank));
            rank++;
        }
        return result;
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<RatingEntryDto> byPlayer(@PathVariable Long playerId) {
        Long rank = ratingService.rank(playerId);
        Double score = ratingService.score(playerId);
        if (rank == null || score == null) {
            return ResponseEntity.notFound().build();
        }

        String name = playerRepository.findById(playerId)
                .map(Player::getName)
                .orElse("Unknown");
        return ResponseEntity.ok(new RatingEntryDto(playerId, name, score.longValue(), rank + 1));
    }
}
