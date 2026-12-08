package com.game.card.infraestructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.game.card.domain.model.Mazo;
import java.util.List;

@Repository
public interface MazoRepository extends JpaRepository<Mazo, Long> {
    boolean existsByNombreAllIgnoringCase(String nombre);

    Mazo findByNombre(String nombre);

    List<Mazo> findByReglasId(Long reglasId);
}
