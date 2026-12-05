package com.game.card.Application.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.ReglasMazoUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.ReglasMazo;
import com.game.card.infraestructure.repository.ReglasMazoRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class ReglasMazoService implements ReglasMazoUseCase {

    private final ReglasMazoRepository reglasMazoRepository;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        reglasMazoRepository.deleteById(id);
    }

    @Override
    public ReglasMazo actualizar(ReglasMazo reglasMazo) {
        if (reglasMazo == null) {
            throw new ResourceNotFoundException("ReglasMazo");
        }
        validarExiste(reglasMazo.getId());
        return reglasMazoRepository.save(reglasMazo);
    }

    @Override
    public Optional<ReglasMazo> obtenerPorId(long id) {
        return reglasMazoRepository.findById(id);
    }

    @Override
    public List<ReglasMazo> obtenerTodos() {
        return reglasMazoRepository.findAll();
    }

    private void validarExiste(long id) {
        reglasMazoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReglasMazo", id));
    }
}
