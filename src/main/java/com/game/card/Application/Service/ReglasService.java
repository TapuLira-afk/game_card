package com.game.card.Application.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.ReglasUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Reglas;
import com.game.card.infraestructure.repository.ReglasMazoRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class ReglasService implements ReglasUseCase {

    private final ReglasMazoRepository reglasMazoRepository;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        reglasMazoRepository.deleteById(id);
    }

    @Override
    public Reglas actualizar(Reglas reglasMazo) {
        if (reglasMazo == null) {
            throw new ResourceNotFoundException("ReglasMazo");
        }
        validarExiste(reglasMazo.getId());
        return reglasMazoRepository.save(reglasMazo);
    }

    @Override
    public Optional<Reglas> obtenerPorId(long id) {
        return reglasMazoRepository.findById(id);
    }

    @Override
    public List<Reglas> obtenerTodos() {
        return reglasMazoRepository.findAll();
    }

    private void validarExiste(long id) {
        reglasMazoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reglas", id));
    }
}
