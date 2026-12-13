package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.game.card.infraestructure.dto.logBatallaDto;

import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Rondas;

public interface RondasUseCase {

    void eliminar(long id);

    Rondas crear(Rondas rondas);

    Rondas actualizar(Rondas rondas);

    Optional<Rondas> obtenerPorId(long id);

    List<Rondas> obtenerTodos();

    List<Rondas> obtenerPorPartida(long partidaId);

    Rondas montarRonda(Mazo mazoBot, Mazo mazoJugador, Reglas reglas, int numRonda,
            Set<Long> usadasLocal, Set<Long> usadasVisitante);

    void seleccionarCriaturaBot(Rondas ronda);

    List<logBatallaDto> simularRonda(Rondas rondas);
}