package com.game.card.infraestructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.game.card.domain.model.Tipo;

public interface TipoRepository extends JpaRepository<Tipo, Long> {
    Tipo findByNombre(String nombre);
}
