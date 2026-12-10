package com.game.card.Application.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.PartidaUseCase;
import com.game.card.Application.UseCase.ReglasUseCase;
import com.game.card.Application.UseCase.RondasUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Ataque;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Partida;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Rondas;
import com.game.card.domain.value_object.EstadoCriatura;
import com.game.card.domain.value_object.Posicion;
import com.game.card.domain.value_object.Resultado;
import com.game.card.domain.value_object.Tablero;
import com.game.card.infraestructure.repository.PartidaRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class PartidaService implements PartidaUseCase {

    private final PartidaRepository partidaRepository;
    private final RondasUseCase rondasService;
    private final ReglasUseCase reglasService;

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
        validarExiste(partida.getId());
        return partidaRepository.save(partida);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Partida> obtenerPorId(Long id) {
        return partidaRepository.findById(id).map(this::inicializarColecciones);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Partida> obtenerTodos() {
        return partidaRepository.findAll();
    }

    @Override
    public Partida crearConPrimeraRonda(Partida partida) {
        if (partida.getLocal().getEquipo() == null || partida.getLocal().getEquipo().isEmpty()) {
            throw new IllegalStateException("El mazo local no tiene cartas.");
        }
        if (partida.getVisitante().getEquipo() == null || partida.getVisitante().getEquipo().isEmpty()) {
            throw new IllegalStateException("El mazo del bot no tiene cartas.");
        }

        // ⬇ NUEVO: sustituye el proxy detached de Reglas por la entidad real
        Long reglasId = partida.getReglas() != null ? partida.getReglas().getId() : null;
        if (reglasId == null) {
            throw new IllegalStateException("La partida no tiene reglas.");
        }
        Reglas reglasReal = reglasService.obtenerPorId(reglasId)
                .orElseThrow(() -> new IllegalStateException("No existe la regla " + reglasId));
        partida.setReglas(reglasReal);

        Rondas r1 = new Rondas();
        r1.setNumeroRonda(1);
        r1.setPartida(partida);
        r1.setBarajaLocal(new ArrayList<>(partida.getLocal().getEquipo()));
        r1.setBarajaVisitante(new ArrayList<>(partida.getVisitante().getEquipo()));
        r1.setTableroLocal(new ArrayList<>());
        r1.setTableroVisitante(new ArrayList<>());

        // Ahora getEstamina() no revienta: reglasReal es entidad real, no proxy
        rondasService.prepararRondaBot(r1, reglasReal.getEstamina().intValue());

        partida.setRondas(new ArrayList<>(List.of(r1)));
        return partidaRepository.save(partida);
    }

    @Override
    public void sacarCartas(Long partidaId, List<Long> cartasIds) {
        Partida partida = partidaRepository.findById(partidaId)
                .orElseThrow(() -> new ResourceNotFoundException("Partida", partidaId));
        List<Rondas> rondas = partida.getRondas();

        if (rondas == null || rondas.isEmpty()) {
            throw new IllegalStateException("No hay una ronda activa en esta partida.");
        }

        Rondas ronda = rondas.get(rondas.size() - 1);
        List<Criatura> baraja = ronda.getBarajaLocal();

        List<Criatura> seleccionadas = baraja.stream()
                .filter(c -> cartasIds.contains(c.getId()))
                .toList();

        if (seleccionadas.isEmpty()) {
            throw new IllegalArgumentException("Las cartas seleccionadas no están en tu baraja.");
        }

        for (Criatura c : seleccionadas) {
            baraja.remove(c);
            if (c.getPosicion() == null) {
                c.setPosicion(Posicion.ATAQUE);
            }
            ronda.getTableroLocal().add(new Tablero(c, EstadoCriatura.VIVO, null));
        }
    }

    @Override
    public void jugarRonda(Long partidaId, Map<String, String> params) {
        Partida partida = partidaRepository.findById(partidaId)
                .orElseThrow(() -> new ResourceNotFoundException("Partida", partidaId));
        List<Rondas> rondas = partida.getRondas();

        if (rondas == null || rondas.isEmpty()) {
            throw new IllegalStateException("No hay una ronda activa para jugar.");
        }

        int totalRondas = partida.getReglas().getRondas().intValue();
        if (rondas.size() >= totalRondas) {
            partida.setResultado(calcularResultado(partida));
            return;
        }

        Rondas actual = rondas.get(rondas.size() - 1);

        List<Tablero> tablero = actual.getTableroLocal();
        for (int i = 0; i < tablero.size(); i++) {
            Tablero casilla = tablero.get(i);
            Criatura c = casilla.criatura();
            if (c == null) {
                continue;
            }

            String pos = params.get("posicion_" + c.getId());
            if (pos != null && !pos.isBlank()) {
                c.setPosicion(Posicion.valueOf(pos));
            }

            Ataque ataqueElegido = casilla.ataqueRealizado();
            String atq = params.get("ataqueId_" + c.getId());
            if (atq != null && !atq.isBlank() && c.getAtaques() != null) {
                Long ataqueId = Long.valueOf(atq);
                ataqueElegido = c.getAtaques().stream()
                        .filter(a -> Objects.equals(a.getId(), ataqueId))
                        .findFirst()
                        .orElse(null);
            }

            tablero.set(i, new Tablero(c, casilla.estado(), ataqueElegido));
        }

        int estamina = partida.getReglas().getEstamina().intValue();
        Rondas siguiente = rondasService.jugarRonda(actual, estamina);
        siguiente.setPartida(partida);
        siguiente.setNumeroRonda(rondas.size() + 1);
        rondas.add(siguiente);

        if (siguiente.getNumeroRonda() > totalRondas) {
            partida.setResultado(calcularResultado(partida));
        }
    }

    private void validarExiste(long id) {
        partidaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partida", id));
    }

    private Partida inicializarColecciones(Partida p) {
        p.getRondas().forEach(r -> {
            r.getTableroLocal().size();
            r.getTableroVisitante().size();
            r.getBarajaLocal().size();
            r.getBarajaVisitante().size();
        });
        return p;
    }

    private Resultado calcularResultado(Partida p) {
        long local = p.getMarcLocal() == null ? 0L : p.getMarcLocal();
        long visitante = p.getMarcVisitante() == null ? 0L : p.getMarcVisitante();
        if (local > visitante)
            return Resultado.VICTORIA_LOCAL;
        if (local < visitante)
            return Resultado.VICTORIA_VISITANTE;
        return Resultado.EMPATE;
    }
}