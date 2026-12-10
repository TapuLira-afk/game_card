package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.Rondas;

public interface RondasUseCase {

    void eliminar(long id);

    Rondas crear(Rondas rondas);

    Rondas actualizar(Rondas rondas);

    Optional<Rondas> obtenerPorId(long id);

    List<Rondas> obtenerTodos();

    List<Rondas> obtenerPorPartida(long partidaId);

    Rondas jugarRonda(Rondas rondaActual, int estamina);

    void prepararRondaBot(Rondas ronda, int estamina);
}