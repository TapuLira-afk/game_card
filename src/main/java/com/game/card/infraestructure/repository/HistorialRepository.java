package com.game.card.infraestructure.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.game.card.domain.model.HistorialPartida;

public interface HistorialRepository extends JpaRepository<HistorialPartida, Long> {
    List<HistorialPartida> findAllByOrderByFechaDesc();

    List<HistorialPartida> findByRondasTotalesOrderByFechaDesc(Long rondasTotales);
}