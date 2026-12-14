package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Reglas;

public interface MazoUseCase {

    void eliminar(long id);

    Mazo actualizar(Mazo mazo);

    void guardar(Mazo mazo);

    Optional<Mazo> obtenerPorId(long id);

    List<Mazo> obtenerTodos();

    void construirMazoAtk(Reglas reglas);

    void construirMazoEqu(Reglas reglas);

    void construirMazoDef(Reglas reglas);

    List<Mazo> obtenerMazosPorRegla(Reglas reglas);

    Set<Long> obtenerIdsCriaturasEnUso();

    Optional<Mazo> elegirMazoBotIdoneo(Mazo mazo);

    void ramdomizarMazo(Mazo mazo);
    void duplicarMazo(Mazo mazo);

}
