package com.game.card.Application.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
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
    private final int NUM_PAGE_MAX = 10;
    private final CriaturaRepository criaturaRepository;
    private final TipoUseCase tipoService;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        criaturaRepository.deleteById(id);
    }

    @Override
    public void crear(Criatura criatura) {
        if (criatura.getId() != 0 && criaturaRepository.existsById(criatura.getId())) {
            throw new IllegalStateException("Ya existe una criatura con id " + criatura.getId());
        }
        if (criaturaRepository.existsByNombreAllIgnoringCase(criatura.getNombre())) {
            throw new IllegalStateException(
                    "Ya existe una criatura con el nombre: " + criatura.getNombre());
        }
        criaturaRepository.save(criatura);
    }

    @Override
    public Criatura actualizar(Criatura criatura) {
        if (criatura == null) {
            throw new ResourceNotFoundException("Criatura");
        }
        validarExiste(criatura.getId());
        if (criaturaRepository.existsByNombreAllIgnoringCaseAndIdNot(criatura.getNombre(), criatura.getId())) {
            throw new IllegalStateException(
                    "Ya existe otra criatura con el nombre: " + criatura.getNombre());
        }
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

    @Override
    public List<Criatura> obtenerTodosOrdenadorPorValor(String ordenacion) {
        Sort.Direction direccion = "desc".equalsIgnoreCase(ordenacion)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        return criaturaRepository.findAll(Sort.by(direccion, "valor"));
    }

    @Override
    public List<Criatura> obtenerPorTipo(Tipo tipo, int cantidad) {
        int limite = Math.max(1, cantidad);
        return criaturaRepository
                .findByTipoOrderByValorDesc(tipo, PageRequest.of(0, limite))
                .getContent();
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

    @Override
    public Page<Criatura> obtenerTodosPage(Long num) {
        Pageable page = PageRequest.of(num.intValue(), NUM_PAGE_MAX);
        return criaturaRepository.findAll(page);
    }

    @Override
    public Page<Criatura> obtenerPorTipoPage(Tipo tipo, Long num) {
        Pageable page = PageRequest.of(num.intValue(), NUM_PAGE_MAX);
        return criaturaRepository.findByTipo(tipo, page);
    }

    public Optional<Criatura> obtenerMejorAtaque(Long valorMax, List<Long> idsExcluidos, Tipo tipo) {
        List<Long> ids = (idsExcluidos == null || idsExcluidos.isEmpty()) ? List.of(-1L) : idsExcluidos;

        return criaturaRepository.findTopAtaque(
                valorMax,
                ids,
                tipo);

    }

    public Optional<Criatura> obtenerMejorDefensa(Long valorMax, List<Long> idsExcluidos, Tipo tipo) {
        List<Long> ids = (idsExcluidos == null || idsExcluidos.isEmpty())
                ? List.of(-1L)
                : idsExcluidos;

        return criaturaRepository.findTopDefensa(
                valorMax,
                ids,
                tipo);
    }

    @Override
    public Optional<Criatura> obtenerMejorValor(Long valorMax, List<Long> idsExcluidos, Tipo tipo) {
        List<Long> ids = (idsExcluidos == null || idsExcluidos.isEmpty())
                ? List.of(-1L)
                : idsExcluidos;

        return criaturaRepository.findTopByValor(
                valorMax,
                ids,
                tipo);
    }

    private void validarExiste(long id) {
        criaturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Criatura", id));
    }

}
