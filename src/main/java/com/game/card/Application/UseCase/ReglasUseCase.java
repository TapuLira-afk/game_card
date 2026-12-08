package com.game.card.Application.UseCase;

import java.util.List;
import java.util.Optional;

import com.game.card.domain.model.Reglas;

public interface ReglasUseCase {

    void eliminar(long id);

    Reglas actualizar(Reglas reglasMazo);

    Optional<Reglas> obtenerPorId(long id);

    List<Reglas> obtenerTodos();

    void crearRegla(Reglas reglas);

    void crearReglasPartidaCorta();

    void crearReglasPartidaMedia();

    void crearReglasPartidaLarga();

    boolean existeReglaPorNombre(String nombre);
}
