package com.game.card.Application.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.ReglasUseCase;
import com.game.card.Application.UseCase.TipoUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Tipo;
import com.game.card.domain.value_object.NumeroElemento;
import com.game.card.infraestructure.repository.ReglasMazoRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class ReglasService implements ReglasUseCase {

    private final ReglasMazoRepository reglasMazoRepository;
    private final TipoUseCase tipoService;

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

    @Override
    public void crearRegla(Reglas reglas) {
        if (reglas == null) {
            throw new ResourceNotFoundException("ReglasMazo");
        }

        try {
            validarExiste(reglas.getId());
        } catch (ResourceNotFoundException e) {
            reglasMazoRepository.save(reglas);
        }
    }

    @Override
    public Reglas crearReglasPartidaCorta() {
        if (reglasMazoRepository.existsByNombre("corta")) {
            return reglasMazoRepository.findByNombre("corta").get();

        }

        Reglas reglas = new Reglas();
        reglas.setNombre("corta");
        reglas.setCartasDistintas(8L);
        reglas.setCosteTotal(100L);
        reglas.setElementosCriatura(generarNumsElementos(2));
        reglas.setRondas(3L);
        reglas.setEstamina(30L);

        return reglasMazoRepository.save(reglas);
    }

    @Override
    public Reglas crearReglasPartidaMedia() {
        if (reglasMazoRepository.existsByNombre("media")) {
            return reglasMazoRepository.findByNombre("media").get();
        }

        Reglas reglas = new Reglas();
        reglas.setNombre("media");
        reglas.setCartasDistintas(10L);
        reglas.setCosteTotal(150L);
        reglas.setElementosCriatura(generarNumsElementos(2));
        reglas.setRondas(5L);
        reglas.setEstamina(40L);

        return reglasMazoRepository.save(reglas);
    }

    @Override
    public Reglas crearReglasPartidaLarga() {
        if (reglasMazoRepository.existsByNombre("larga")) {
            return reglasMazoRepository.findByNombre("larga").get();
        }

        Reglas reglas = new Reglas();
        reglas.setNombre("larga");
        reglas.setCartasDistintas(12L);
        reglas.setCosteTotal(200L);
        reglas.setElementosCriatura(generarNumsElementos(3));
        reglas.setRondas(10L);
        reglas.setEstamina(60L);

        return reglasMazoRepository.save(reglas);
    }

    private List<NumeroElemento> generarNumsElementos(int numero) {
        return tipoService.obtenerTodos().stream()
                .map(t -> new NumeroElemento(t, t.getNombre().toLowerCase().equals("woke") || t.getNombre()
                        .toLowerCase().equals(
                                "racista") ? numero - 1 : numero))
                .toList();
    }

    public boolean existeReglaPorNombre(String nombre) {
        return reglasMazoRepository.existsByNombre(nombre);
    }

    @Override
    public Optional<Reglas> obtenerPorNombre(String nombre) {
        return reglasMazoRepository.findByNombre(nombre);
    }
}
