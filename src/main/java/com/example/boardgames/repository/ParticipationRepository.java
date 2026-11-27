package com.example.boardgames.repository;

import com.example.boardgames.entity.Participation;
import com.example.boardgames.entity.ParticipationId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipationRepository extends JpaRepository<Participation, ParticipationId> {
}
