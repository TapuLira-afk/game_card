package com.game.card.infraestructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.game.card.domain.model.Rondas;
import java.util.List;

public interface RondasRepository extends JpaRepository<Rondas, Long> {
    List<Rondas> findByPartidaId(Long partidaId);
}