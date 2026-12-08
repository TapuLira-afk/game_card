package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.Tipo;

public interface TipoUseCase {

    void eliminar(long id);

    Tipo actualizar(Tipo tipo);

    Optional<Tipo> obtenerPorId(long id);

    List<Tipo> obtenerTodos();

    Tipo obtenerPorNombre(String nombre);

    long contarTodos();
}
