package com.game.card.Application.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.Application.UseCase.TipoUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Tipo;
import com.game.card.infraestructure.repository.CriaturaRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CriaturaService implements CriaturaUseCase {

    private final CriaturaRepository criaturaRepository;
    private final TipoUseCase tipoService;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        criaturaRepository.deleteById(id);
    }

    @Override
    public Criatura actualizar(Criatura criatura) {
        if (criatura == null) {
            throw new ResourceNotFoundException("Criatura");
        }
        validarExiste(criatura.getId());
        return criaturaRepository.save(criatura);
    }

    @Override
    public Optional<Criatura> obtenerPorId(long id) {
        return criaturaRepository.findById(id);
    }

    @Override
    public List<Criatura> obtenerTodos() {
        return criaturaRepository.findAll();
    }

    private void validarExiste(long id) {
        criaturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Criatura", id));
    }

    @Override
    public List<Criatura> obtenerTopCriaturasTipos() {
        List<Tipo> tipos = tipoService.obtenerTodos();
        List<Criatura> criaturas = new ArrayList<>();

        tipos.forEach(t -> {
            criaturas.add(criaturaRepository.findTop1ByTipoOrderByValorDesc(t).get());
        });

        return criaturas;
    }
}
