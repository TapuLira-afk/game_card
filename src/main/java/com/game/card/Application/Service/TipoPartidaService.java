package com.game.card.Application.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.TipoPartidaUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.TipoPartida;
import com.game.card.infraestructure.repository.TipoPartidaRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class TipoPartidaService implements TipoPartidaUseCase {

    private final TipoPartidaRepository tipoPartidaRepository;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        tipoPartidaRepository.deleteById(id);
    }

    @Override
    public TipoPartida actualizar(TipoPartida tipoPartida) {
        if (tipoPartida == null) {
            throw new ResourceNotFoundException("TipoPartida");
        }
        validarExiste(tipoPartida.getId());
        return tipoPartidaRepository.save(tipoPartida);
    }

    @Override
    public Optional<TipoPartida> obtenerPorId(long id) {
        return tipoPartidaRepository.findById(id);
    }

    @Override
    public List<TipoPartida> obtenerTodos() {
        return tipoPartidaRepository.findAll();
    }

    private void validarExiste(long id) {
        tipoPartidaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TipoPartida", id));
    }
}
