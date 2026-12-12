package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.HistorialPartida;

public interface HistorialUseCase {
    HistorialPartida finalizar(Long idPartida);

    Optional<HistorialPartida> obtenerPorId(Long id);

    List<HistorialPartida> obtenerTodas(Long tipo);
}