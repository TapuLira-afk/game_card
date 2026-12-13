package com.game.card.Application.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.RondasUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Rondas;
import com.game.card.domain.value_object.Danos;
import com.game.card.domain.value_object.Posicion;
import com.game.card.infraestructure.dto.logBatallaDto;
import com.game.card.infraestructure.repository.RondasRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class RondasService implements RondasUseCase {
    private static final double MULT_SUPEREFICAZ = 1.5;
    private static final double MULT_DEBIL = 0.5;
    private static final double MULT_NEUTRAL = 1.0;
    private static final double MULT_DEFENSA_POSICION = 1.6;
    private static final double MULT_ATAQUE_DEFENSA = 0.5;
    private static final int MAX_TURNOS = 100;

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

    public Rondas montarRonda(Mazo mazoBot, Mazo mazoJugador, Reglas reglas, int numRonda,
            Set<Long> usadasLocal, Set<Long> usadasVisitante) {
        Rondas ronda = new Rondas();
        ronda.setNumeroRonda(numRonda);

        List<Criatura> barajaLocal = mazoJugador.getEquipo().stream()
                .filter(c -> !usadasLocal.contains(c.getId()))
                .collect(Collectors.toCollection(ArrayList::new));
        List<Criatura> barajaVisitante = mazoBot.getEquipo().stream()
                .filter(c -> !usadasVisitante.contains(c.getId()))
                .collect(Collectors.toCollection(ArrayList::new));

        int maxCartas = reglas.getNumCartas().intValue();

        for (int i = 0; i < maxCartas && !barajaLocal.isEmpty(); i++) {
            ronda.getTableroLocal().add(barajaLocal.remove(0));
        }
        for (int i = 0; i < maxCartas && !barajaVisitante.isEmpty(); i++) {
            ronda.getTableroVisitante().add(barajaVisitante.remove(0));
        }

        ronda.getBarajaLocal().addAll(barajaLocal);
        ronda.getBarajaVisitante().addAll(barajaVisitante);
        return ronda;
    }

    public void seleccionarCriaturaBot(Rondas ronda) {
        List<Criatura> tablero = new ArrayList<>(ronda.getTableroVisitante());
        if (tablero.isEmpty()) {
            return;
        }
        Criatura elegida = tablero.get(ThreadLocalRandom.current().nextInt(tablero.size()));
        ronda.setCriaturaSeleccionadaVisitante(elegida);
    }

    public List<logBatallaDto> simularRonda(Rondas rondas) {
        List<logBatallaDto> logs = new ArrayList<>();
        rondas.setMarcLocal(0);
        rondas.setMarcVisitante(0);

        Criatura local = rondas.getCriaturaSeleccionadaLocal();
        Criatura visitante = rondas.getCriaturaSeleccionadaVisitante();
        if (local == null || visitante == null) {
            return logs;
        }

        int vidaLocal = local.getVida().intValue();
        int vidaVisitante = visitante.getVida().intValue();
        int defensaLocal = (int) defensaEfectiva(local);
        int defensaVisitante = (int) defensaEfectiva(visitante);
        Danos danos = calcularDanosPorTurno(local, visitante);

        int turnos = 0;
        while (vidaLocal > 0 && vidaVisitante > 0 && turnos < MAX_TURNOS) {
            vidaLocal = vidaLocal - danos.aLocal();
            vidaVisitante = vidaVisitante - danos.aVisitante();
            turnos++;

            logs.add(new logBatallaDto(
                    "Turno " + turnos + " - " + local.getNombre(),
                    danos.aVisitante(),
                    vidaLocal,
                    defensaLocal));

            logs.add(new logBatallaDto(
                    "Turno " + turnos + " - " + visitante.getNombre(),
                    danos.aLocal(),
                    vidaVisitante,
                    defensaVisitante));
        }

        rondas.getBarajaLocal().remove(local);
        rondas.getBarajaVisitante().remove(visitante);
        boolean localVivo = vidaLocal > 0;
        boolean visitanteVivo = vidaVisitante > 0;

        if (localVivo && !visitanteVivo) {
            rondas.setMarcLocal(1);
        } else if (visitanteVivo && !localVivo) {
            rondas.setMarcVisitante(1);
        }

        return logs;
    }

    private Danos calcularDanosPorTurno(Criatura local, Criatura visitante) {
        int danoVisitanteALocal = (int) (visitante.getNivelAtaque() * calcularDaño(visitante, local));
        int danoLocalAVisitante = (int) (local.getNivelAtaque() * calcularDaño(local, visitante));

        if (visitante.getPosicion() == Posicion.DEFENSA) {
            danoVisitanteALocal = (int) (danoVisitanteALocal * MULT_ATAQUE_DEFENSA);
        }
        if (local.getPosicion() == Posicion.DEFENSA) {
            danoLocalAVisitante = (int) (danoLocalAVisitante * MULT_ATAQUE_DEFENSA);
        }

        int recibidoLocal = (int) defensaEfectiva(local) - danoVisitanteALocal;
        int recibidoVisitante = (int) defensaEfectiva(visitante) - danoLocalAVisitante;

        return new Danos(Math.abs(recibidoLocal), Math.abs(recibidoVisitante));
    }

    private double calcularDaño(Criatura atacante, Criatura defensor) {
        if (atacante == null || defensor == null || atacante.getTipo() == null) {
            return MULT_NEUTRAL;
        }

        Long idTipoDefensor = defensor.getTipo() != null ? defensor.getTipo().getId() : null;

        boolean esEfectivo = atacante.getTipo().getEfectividades() != null
                && atacante.getTipo().getEfectividades().stream()
                        .anyMatch(t -> Objects.equals(t.getId(), idTipoDefensor));
        if (esEfectivo) {
            return MULT_SUPEREFICAZ;
        }

        boolean esDebil = atacante.getTipo().getDebilidades() != null
                && atacante.getTipo().getDebilidades().stream()
                        .anyMatch(t -> Objects.equals(t.getId(), idTipoDefensor));
        return esDebil ? MULT_DEBIL : MULT_NEUTRAL;
    }

    private double defensaEfectiva(Criatura c) {
        double defensa = c.getNivelDefensa();
        if (c.getPosicion() == Posicion.DEFENSA) {
            defensa *= MULT_DEFENSA_POSICION;
        }
        return defensa;
    }
}