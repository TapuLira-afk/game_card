package com.game.card.Application.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.RondasUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Rondas;
import com.game.card.infraestructure.repository.RondasRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class RondasService implements RondasUseCase {

    private final RondasRepository rondasRepository;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        rondasRepository.deleteById(id);
    }

    @Override
    public Rondas crear(Rondas rondas) {
        if (rondas.getId() != null && rondasRepository.existsById(rondas.getId())) {
            throw new IllegalStateException("Ya existe una ronda con id " + rondas.getId());
        }
        return rondasRepository.save(rondas);
    }

    @Override
    public Rondas actualizar(Rondas rondas) {
        if (rondas == null) {
            throw new ResourceNotFoundException("Rondas");
        }
        validarExiste(rondas.getId());
        return rondasRepository.save(rondas);
    }

    @Override
    public Optional<Rondas> obtenerPorId(long id) {
        return rondasRepository.findById(id);
    }

    @Override
    public List<Rondas> obtenerTodos() {
        return rondasRepository.findAll();
    }

    @Override
    public List<Rondas> obtenerPorPartida(long partidaId) {
        return rondasRepository.findByPartidaId(partidaId);
    }

    private void validarExiste(Long id) {
        if (id == null) {
            throw new ResourceNotFoundException("Rondas");
        }
        rondasRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rondas", id));
    }
}
