package com.example.boardgames.repository;

import com.example.boardgames.entity.Participation;
import com.example.boardgames.entity.ParticipationId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParticipationRepository extends JpaRepository<Participation, ParticipationId> {

    @Query(
            value = "SELECT * FROM participations WHERE player_id = :playerId AND place = 1",
            nativeQuery = true
    )
    List<Participation> findWinsByPlayerId(@Param("playerId") Long playerId);

    @Query("SELECT p.player.id, SUM(p.score) FROM Participation p GROUP BY p.player.id")
    List<Object[]> sumScoresByPlayer();
}
