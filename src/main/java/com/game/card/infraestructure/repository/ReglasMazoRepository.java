package com.game.card.infraestructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.game.card.domain.model.Reglas;
import java.util.Optional;

public interface ReglasMazoRepository extends JpaRepository<Reglas, Long> {

    boolean existsByNombre(String nombre);

    Optional<Reglas> findByNombre(String nombre);

}
