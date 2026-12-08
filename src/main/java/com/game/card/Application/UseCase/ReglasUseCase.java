package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.Reglas;

public interface ReglasUseCase {

    void eliminar(long id);

    Reglas actualizar(Reglas reglasMazo);

    Optional<Reglas> obtenerPorId(long id);

    Optional<Reglas> obtenerPorNombre(String nombre);

    List<Reglas> obtenerTodos();

    void crearRegla(Reglas reglas);

    Reglas crearReglasPartidaCorta();

    Reglas crearReglasPartidaMedia();

    Reglas crearReglasPartidaLarga();

    boolean existeReglaPorNombre(String nombre);
}
