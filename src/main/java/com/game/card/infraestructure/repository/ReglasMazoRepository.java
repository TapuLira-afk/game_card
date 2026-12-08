package com.game.card.infraestructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.game.card.domain.model.Reglas;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReglasMazoRepository extends JpaRepository<Reglas, Long> {

    boolean existsByNombre(String nombre);

    Optional<Reglas> findByNombre(String nombre);

}
