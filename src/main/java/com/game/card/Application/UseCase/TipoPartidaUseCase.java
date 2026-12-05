package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.TipoPartida;

public interface TipoPartidaUseCase {

    void eliminar(long id);

    TipoPartida actualizar(TipoPartida tipoPartida);

    Optional<TipoPartida> obtenerPorId(long id);

    List<TipoPartida> obtenerTodos();
}
