package com.game.card.Application.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.PartidaUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Partida;
import com.game.card.domain.model.Rondas;
import com.game.card.domain.value_object.Resultado;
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

        return partidaRepository.save(partida);
    }

    @Override
    public Optional<Partida> obtenerPorId(Long id) {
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

    public Map<Integer, String> progresoPartida(Partida partida) {
        if (partida == null || partida.getReglas() == null) {
            return Collections.emptyMap();
        }

        int total = partida.getReglas().getRondas().intValue();
        List<Rondas> rondas = partida.getRondas() == null ? List.of() : partida.getRondas();

        Map<Integer, String> progreso = new LinkedHashMap<>();
        for (int n = 1; n <= total; n++) {
            final int numero = n;
            String estado = rondas.stream()
                    .filter(r -> r.getNumeroRonda() == numero)
                    .findFirst()
                    .map(this::describirRonda)
                    .orElse("Pendiente");
            progreso.put(n, estado);
        }
        return progreso;
    }

    private String describirRonda(Rondas ronda) {
        boolean sinJugar = ronda.getMarcLocal() == 0
                && ronda.getMarcVisitante() == 0
                && ronda.getTableroLocal().isEmpty()
                && ronda.getTableroVisitante().isEmpty();

        if (sinJugar) {
            return "pendiente";
        }

        if (ronda.getMarcLocal() > ronda.getMarcVisitante()) {
            return "ganada";
        }
        if (ronda.getMarcVisitante() > ronda.getMarcLocal()) {
            return "perdida";
        }
        return "empate";
    }

    public void calcularResultado(Partida partida) {
        List<Rondas> jugadas = partida.getRondas().stream()
                .filter(r -> r.getCriaturaSeleccionadaLocal() != null
                        && r.getCriaturaSeleccionadaVisitante() != null)
                .toList();

        long victoriasLocal = jugadas.stream().filter(r -> r.getMarcLocal() > r.getMarcVisitante()).count();
        long victoriasVisitante = jugadas.stream().filter(r -> r.getMarcVisitante() > r.getMarcLocal()).count();
        long empates = jugadas.stream().filter(r -> r.getMarcLocal() == r.getMarcVisitante()).count();

        partida.setMarcLocal(victoriasLocal);
        partida.setMarcVisitante(victoriasVisitante);
        partida.setRondasEmpatadas(empates);

        partida.setResultado(victoriasLocal > victoriasVisitante ? Resultado.VICTORIA_LOCAL
                : victoriasVisitante > victoriasLocal ? Resultado.VICTORIA_VISITANTE
                        : Resultado.EMPATE);
    }

    public void abandonarPartida(Partida partida) {
        if (partida == null || partida.getRondas() == null)
            return;

        for (Rondas ronda : partida.getRondas()) {
            boolean jugada = ronda.getCriaturaSeleccionadaLocal() != null
                    && ronda.getCriaturaSeleccionadaVisitante() != null;
            if (jugada)
                continue;

            ronda.setMarcLocal(0);
            ronda.setMarcVisitante(1);

        }

        calcularResultado(partida);
    }

    @Override
    public List<Partida> obtenerTerminadas(Long tipo) {
        return tipo == null
                ? partidaRepository.findTerminadas()
                : partidaRepository.findTerminadasPorTipo(tipo);
    }
}