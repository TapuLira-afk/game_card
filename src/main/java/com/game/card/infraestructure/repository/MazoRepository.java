package com.game.card.infraestructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.game.card.domain.model.Mazo;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface MazoRepository extends JpaRepository<Mazo, Long> {
    boolean existsByNombreAllIgnoringCase(String nombre);

    Optional<Mazo> findByNombre(String nombre);

    List<Mazo> findByReglasId(Long reglasId);

    @Query("select distinct c.id from Mazo m join m.equipo c")
    Set<Long> findIdsCriaturasEnUso();
}
