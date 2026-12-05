package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.Criatura;

public interface CriaturaUseCase {

    void eliminar(long id);

    Criatura actualizar(Criatura criatura);

    Optional<Criatura> obtenerPorId(long id);

    List<Criatura> obtenerTodos();

    List<Criatura> obtenerTopCriaturasTipos();
}
