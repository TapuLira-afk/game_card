package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.ReglasMazo;

public interface ReglasMazoUseCase {

    void eliminar(long id);

    ReglasMazo actualizar(ReglasMazo reglasMazo);

    Optional<ReglasMazo> obtenerPorId(long id);

    List<ReglasMazo> obtenerTodos();
}
