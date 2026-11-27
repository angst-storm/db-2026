package com.example.boardgames.repository;

import com.example.boardgames.entity.Rulebook;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RulebookRepository extends JpaRepository<Rulebook, Long> {
}
