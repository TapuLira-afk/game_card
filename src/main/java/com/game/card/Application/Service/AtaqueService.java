package com.game.card.Application.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.AtaqueUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Ataque;
import com.game.card.infraestructure.repository.AtaqueRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AtaqueService implements AtaqueUseCase {
    private final int RANGO_BAJO = 3;
    private final int RANGO_MEDIO = 7;
    private final int RANGO_ALTO = 10;

    private final AtaqueRepository ataqueRepository;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        ataqueRepository.deleteById(id);
    }

    @Override
    public Ataque actualizar(Ataque ataque) {
        if (ataque == null) {
            throw new ResourceNotFoundException("Ataque");
        }
        validarExiste(ataque.getId());
        return ataqueRepository.save(ataque);
    }

    @Override
    public Optional<Ataque> obtenerPorId(long id) {
        return ataqueRepository.findById(id);
    }

    @Override
    public List<Ataque> obtenerTodos() {
        return ataqueRepository.findAll();
    }

    private void validarExiste(long id) {
        ataqueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ataque", id));
    }

    @Override
    public List<Ataque> obtenerRangoBajo() {
        return ataqueRepository.findByCosteEstaminaBetween(0, RANGO_BAJO);
    }

    @Override
    public List<Ataque> obtenerRangoMedio() {
        return ataqueRepository.findByCosteEstaminaBetween(RANGO_BAJO + 1, RANGO_MEDIO);

    }

    @Override
    public List<Ataque> obtenerRangoAlto() {
        return ataqueRepository.findByCosteEstaminaBetween(RANGO_MEDIO + 1, RANGO_ALTO);

    }
}
