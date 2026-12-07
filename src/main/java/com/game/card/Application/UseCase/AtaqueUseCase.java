package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.Ataque;

public interface AtaqueUseCase {

    void eliminar(long id);

    Ataque actualizar(Ataque ataque);

    Optional<Ataque> obtenerPorId(long id);

    List<Ataque> obtenerTodos();

    List<Ataque> obtenerRangoBajo();

    List<Ataque> obtenerRangoMedio();

    List<Ataque> obtenerRangoAlto();

}
