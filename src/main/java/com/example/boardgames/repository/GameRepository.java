package com.example.boardgames.repository;

import com.example.boardgames.entity.Game;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> {

    Optional<Game> findByTitle(String title);
}
