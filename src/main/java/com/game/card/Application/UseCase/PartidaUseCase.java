package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.game.card.domain.model.Partida;

public interface PartidaUseCase {

    void eliminar(long id);

    Partida crear(Partida partida);

    Partida actualizar(Partida partida);

    Optional<Partida> obtenerPorId(Long id);

    List<Partida> obtenerTodos();

    Map<Integer, String> progresoPartida(Partida partida);

    void calcularResultado(Partida partida);

    void abandonarPartida(Partida partida);

    List<Partida> obtenerTerminadas(Long tipo);

}
