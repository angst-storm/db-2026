package com.example.boardgames.repository;

import com.example.boardgames.entity.GameSession;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {

    @Query("SELECT gs FROM GameSession gs WHERE gs.game.title = :title")
    List<GameSession> findByGameTitle(@Param("title") String title);
}
