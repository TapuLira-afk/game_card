package com.game.card.infraestructure.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

        @Query("""
                        SELECT c FROM Criatura c
                        WHERE c.valor < :valorMax
                          AND c.id NOT IN :idsExcluidos
                          AND (:tipo IS NULL OR c.tipo = :tipo)
                        ORDER BY c.nivelAtaque DESC
                        LIMIT 1
                        """)
        Optional<Criatura> findTopAtaque(
                        @Param("valorMax") Long valorMax,
                        @Param("idsExcluidos") List<Long> idsExcluidos,
                        @Param("tipo") Tipo tipo);

        @Query("""
                        SELECT c FROM Criatura c
                        WHERE c.valor < :valorMax
                          AND c.id NOT IN :idsExcluidos
                          AND (:tipo IS NULL OR c.tipo = :tipo)
                        ORDER BY c.nivelDefensa DESC
                        LIMIT 1
                        """)
        Optional<Criatura> findTopDefensa(
                        @Param("valorMax") Long valorMax,
                        @Param("idsExcluidos") List<Long> idsExcluidos,
                        @Param("tipo") Tipo tipo);

        @Query("""
                        SELECT c FROM Criatura c
                        WHERE c.valor < :valorMax
                          AND c.id NOT IN :idsExcluidos
                          AND (:tipo IS NULL OR c.tipo = :tipo)
                        ORDER BY c.valor DESC
                        LIMIT 1
                        """)
        Optional<Criatura> findTopByValor(
                        @Param("valorMax") Long valorMax,
                        @Param("idsExcluidos") List<Long> idsExcluidos,
                        @Param("tipo") Tipo tipo);

        @Query("""
                        SELECT c FROM Criatura c
                        WHERE c.valor < :valorMax
                          AND c.id NOT IN :idsExcluidos
                        ORDER BY c.nivelAtaque DESC
                        LIMIT 1
                        """)
        Optional<Criatura> findTopAtaque(
                        @Param("valorMax") Long valorMax,
                        @Param("idsExcluidos") List<Long> idsExcluidos);

        @Query("""
                        SELECT c FROM Criatura c
                        WHERE c.valor < :valorMax
                          AND c.id NOT IN :idsExcluidos
                        ORDER BY c.nivelDefensa DESC
                        LIMIT 1
                        """)
        Optional<Criatura> findTopDefensa(
                        @Param("valorMax") Long valorMax,
                        @Param("idsExcluidos") List<Long> idsExcluidos);

        @Query("""
                        SELECT c FROM Criatura c
                        WHERE c.valor < :valorMax
                          AND c.id NOT IN :idsExcluidos
                        ORDER BY c.valor DESC
                        LIMIT 1
                        """)
        Optional<Criatura> findTopByValor(
                        @Param("valorMax") Long valorMax,
                        @Param("idsExcluidos") List<Long> idsExcluidos);
        boolean existsByNombreAllIgnoringCase(String nombre);

        boolean existsByNombreAllIgnoringCaseAndIdNot(String nombre, Long id);

}
