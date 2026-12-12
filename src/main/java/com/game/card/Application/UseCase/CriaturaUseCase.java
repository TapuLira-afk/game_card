package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Tipo;

public interface CriaturaUseCase {

    void eliminar(long id);

    Criatura actualizar(Criatura criatura);

    Optional<Criatura> obtenerPorId(long id);

    List<Criatura> obtenerTodos();

    List<Criatura> obtenerPorTipo(Tipo tipo, int cantidad);

    Page<Criatura> obtenerTodosPage(Long num);

    Page<Criatura> obtenerPorTipoPage(Tipo tipo, Long num);

    List<Criatura> obtenerTopCriaturasTipos();

    void crear(Criatura criatura);

    Optional<Criatura> obtenerMejorAtaque(Long valorMax, List<Long> idsExcluidos, Tipo tipo);

    Optional<Criatura> obtenerMejorDefensa(Long valorMax, List<Long> idsExcluidos, Tipo tipo);

    Optional<Criatura> obtenerMejorValor(Long valorMax, List<Long> idsExcluidos, Tipo tipo);

    List<Criatura> obtenerTodosOrdenadorPorValor(String ordenacion);

}
