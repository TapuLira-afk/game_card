package com.game.card.Application.Service;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.PartidaUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Partida;
import com.game.card.infraestructure.repository.PartidaRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class PartidaService implements PartidaUseCase {

    private final PartidaRepository partidaRepository;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        partidaRepository.deleteById(id);
    }

    @Override
    public Partida crear(Partida partida) {
        if (partida.getId() != 0 && partidaRepository.existsById(partida.getId())) {
            throw new IllegalStateException("Ya existe una partida con id " + partida.getId());
        }
        return partidaRepository.save(partida);
    }

    @Override
    public Partida actualizar(Partida partida) {
        if (partida == null) {
            throw new ResourceNotFoundException("Partida");
        }
        validarExiste(partida.getId());
        return partidaRepository.save(partida);
    }

    @Override
    public Optional<Partida> obtenerPorId(long id) {
        return partidaRepository.findById(id);
    }

    @Override
    public List<Partida> obtenerTodos() {
        return partidaRepository.findAll();
    }

    private void validarExiste(long id) {
        partidaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partida", id));
    }

    // private Partida simularRondaBot(Partida partida, int numeroRonda) {
    // Random random = new Random();

    // int num = random.nextInt(10) + 1;
    // }

}
