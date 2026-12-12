package com.game.card.infraestructure.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.game.card.domain.model.Partida;

public interface PartidaRepository extends JpaRepository<Partida, Long> {
    @Query("select p from Partida p where p.resultado is not null order by p.fecha desc")
    List<Partida> findTerminadas();

    @Query("select p from Partida p where p.resultado is not null and p.reglas.rondas = :tipo order by p.fecha desc")
    List<Partida> findTerminadasPorTipo(@Param("tipo") Long tipo);
}
