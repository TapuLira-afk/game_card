package com.game.card.Application.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.TipoUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Tipo;
import com.game.card.infraestructure.repository.TipoRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class TipoService implements TipoUseCase {

    private final TipoRepository tipoRepository;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        tipoRepository.deleteById(id);
    }

    @Override
    public Tipo actualizar(Tipo tipo) {
        if (tipo == null) {
            throw new ResourceNotFoundException("Tipo");
        }
        validarExiste(tipo.getId());
        return tipoRepository.save(tipo);
    }

    @Override
    public Optional<Tipo> obtenerPorId(long id) {
        return tipoRepository.findById(id);
    }

    @Override
    public List<Tipo> obtenerTodos() {
        return tipoRepository.findAll();
    }

    private void validarExiste(long id) {
        tipoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo", id));
    }

    @Override
    public Tipo obtenerPorNombre(String nombre) {
        return tipoRepository.findByNombre(nombre);
    }

    @Override
    public long contarTodos() {
        return tipoRepository.count();
    }
}
