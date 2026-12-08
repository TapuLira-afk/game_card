package com.game.card.infraestructure.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Tipo;

@Repository
public interface CriaturaRepository extends JpaRepository<Criatura, Long> {

    Optional<Criatura> findTop1ByTipoOrderByValorDesc(Tipo tipo);

    Page<Criatura> findByTipo(Tipo tipo, Pageable pageable);

    boolean existsByNombre(String nombre);

    List<Criatura> findByValorLessThan(Long limite);

    List<Criatura> findByValorLessThanAndIdNotIn(Long limite, Collection<Long> idsExcluir);

}
