package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.Mazo;

public interface MazoUseCase {

    void eliminar(long id);

    Mazo actualizar(Mazo mazo);

    Optional<Mazo> obtenerPorId(long id);

    List<Mazo> obtenerTodos();

    Mazo construirMazoAtk();

    Mazo construirMazoEqu();

    Mazo construirMazoDef();

}
