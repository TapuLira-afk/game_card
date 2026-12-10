package com.game.card.Application.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.RondasUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Ataque;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Partida;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Rondas;
import com.game.card.domain.value_object.EstadoCriatura;
import com.game.card.domain.value_object.Modo;
import com.game.card.domain.value_object.Posicion;
import com.game.card.domain.value_object.Stat;
import com.game.card.domain.value_object.Tablero;
import com.game.card.infraestructure.repository.RondasRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class RondasService implements RondasUseCase {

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

    public Rondas jugarRonda(Rondas rondaActual, int estamina) {
        Rondas siguienteRonda = new Rondas();
        siguienteRonda.setPartida(rondaActual.getPartida());
        siguienteRonda.setNumeroRonda(rondaActual.getNumeroRonda() + 1);

        List<Tablero> locales = rondaActual.getTableroLocal() != null
                ? new ArrayList<>(rondaActual.getTableroLocal())
                : new ArrayList<>();
        List<Tablero> visitantes = rondaActual.getTableroVisitante() != null
                ? new ArrayList<>(rondaActual.getTableroVisitante())
                : new ArrayList<>();

        siguienteRonda.setTableroLocal(locales);
        siguienteRonda.setTableroVisitante(visitantes);

        simularRondaBot(siguienteRonda, estamina);

        int limite = Math.min(3, Math.min(locales.size(), visitantes.size()));

        for (int i = 0; i < limite; i++) {
            Tablero tl = locales.get(i);
            Tablero tv = visitantes.get(i);

            aplicarSubidaStat(tl);
            aplicarSubidaStat(tv);

            double defensaLocal = calcularDefensa(tl);
            double defensaVisitante = calcularDefensa(tv);

            aplicarAtaqueYDanio(tv, tl, defensaLocal);
            aplicarAtaqueYDanio(tl, tv, defensaVisitante);
        }

        actualizarEstadosTablero(locales);
        actualizarEstadosTablero(visitantes);

        return siguienteRonda;
    }

    private void aplicarSubidaStat(Tablero casilla) {
        if (casilla == null || casilla.criatura() == null || casilla.ataqueRealizado() == null) {
            return;
        }
        Ataque ataque = casilla.ataqueRealizado();
        if (ataque.getModo() != Modo.SUBIDA_STAT) {
            return;
        }

        Criatura criatura = casilla.criatura();
        if (ataque.getAtaque() != null && ataque.getAtaque().getValor() != null && ataque.getAtaque().getValor() > 0) {
            int incrementoAtaque = ataque.getAtaque().getValor().intValue();
            criatura.setNivelAtaque(criatura.getNivelAtaque() + incrementoAtaque);
        }
        if (ataque.getDefensa() != null && ataque.getDefensa().getValor() != null
                && ataque.getDefensa().getValor() > 0) {
            int incrementoDefensa = ataque.getDefensa().getValor().intValue();
            criatura.setNivelDefensa(criatura.getNivelDefensa() + incrementoDefensa);
        }
    }

    private double calcularDefensa(Tablero casilla) {
        if (casilla == null || casilla.criatura() == null || casilla.ataqueRealizado() == null) {
            return 0.0;
        }
        Ataque ataque = casilla.ataqueRealizado();
        if (ataque.getModo() == Modo.SUBIDA_STAT || casilla.criatura().getPosicion() != Posicion.DEFENSA) {
            return 0.0;
        }

        Criatura criatura = casilla.criatura();
        double defBase = (ataque.getDefensa() != null && ataque.getDefensa().getValor() != null)
                ? ataque.getDefensa().getValor()
                : 0.0;

        if (defBase <= 0.0) {
            return 0.0;
        }

        if (ataque.getDefensa() != null && ataque.getDefensa().getResquicio() != null
                && ataque.getDefensa().getResquicio() > 0.0) {
            double vidaRestante = criatura.getVida()
                    - (ataque.getDefensa().getResquicio() * criatura.getVida() / 100.0);
            criatura.setVida(Math.max(0L, Math.round(vidaRestante)));
        }

        return defBase * criatura.getNivelDefensa() / 100.0;
    }

    private void aplicarAtaqueYDanio(Tablero atacante, Tablero objetivo, double defensaObjetivo) {
        if (atacante == null || objetivo == null
                || atacante.criatura() == null || objetivo.criatura() == null
                || atacante.ataqueRealizado() == null) {
            return;
        }

        Ataque ataque = atacante.ataqueRealizado();
        if (ataque.getModo() == Modo.SUBIDA_STAT || atacante.criatura().getPosicion() != Posicion.ATAQUE) {
            return;
        }

        Criatura criaturaAtacante = atacante.criatura();
        Criatura criaturaObjetivo = objetivo.criatura();

        double atqBase = (ataque.getAtaque() != null && ataque.getAtaque().getValor() != null)
                ? ataque.getAtaque().getValor()
                : 0.0;

        if (atqBase <= 0.0) {
            return;
        }

        if (ataque.getAtaque() != null && ataque.getAtaque().getResquicio() != null
                && ataque.getAtaque().getResquicio() > 0.0) {
            double vidaRestanteAtacante = criaturaAtacante.getVida()
                    - (ataque.getAtaque().getResquicio() * criaturaAtacante.getVida() / 100.0);
            criaturaAtacante.setVida(Math.max(0L, Math.round(vidaRestanteAtacante)));
        }

        double danioBruto = atqBase * criaturaAtacante.getNivelAtaque() / 100.0;
        double danioFinal = Math.max(0.0, danioBruto - defensaObjetivo);

        long nuevaVida = Math.max(0L, criaturaObjetivo.getVida() - Math.round(danioFinal));
        criaturaObjetivo.setVida(nuevaVida);
    }

    private void actualizarEstadosTablero(List<Tablero> tablero) {
        if (tablero == null) {
            return;
        }

        for (int i = 0; i < tablero.size(); i++) {
            Tablero casilla = tablero.get(i);
            if (casilla == null || casilla.criatura() == null) {
                continue;
            }

            long vidaActual = casilla.criatura().getVida() != null ? casilla.criatura().getVida() : 0L;
            if (vidaActual <= 0L) {
                casilla.criatura().setVida(0L);
                if (casilla.estado() != EstadoCriatura.MUERTO) {
                    tablero.set(i, new Tablero(
                            casilla.criatura(),
                            EstadoCriatura.MUERTO,
                            casilla.ataqueRealizado()));
                }
            }
        }
    }

    private void simularRondaBot(Rondas rondas, int estamina) {
        Random random = new Random();
        List<Criatura> tablero = new ArrayList<>();
        int estaminaRest = estamina;
        for (int i = 0; i < 3; i++) {
            int numC = random.nextInt(0, rondas.getBarajaVisitante().size() + 1);
            Criatura criatura = rondas.getBarajaVisitante().get(numC);

            criatura.setPosicion(Posicion.aleatoria());

            tablero.add(criatura);
        }

        for (Criatura c : tablero) {
            Optional<Ataque> ataque = elegirAtaqueAleatorio(c, estaminaRest);

            if (!ataque.isPresent()) {
                rondas.getTableroVisitante().add(new Tablero(c, EstadoCriatura.VIVO, ataque.get()));
                estaminaRest -= ataque.get().getCosteEstamina();
                continue;
            }

            c.setPosicion(Posicion.DEFENSA);
            rondas.getTableroVisitante().add(new Tablero(c, EstadoCriatura.VIVO, null));
        }
    }

    private Optional<Ataque> elegirAtaqueAleatorio(Criatura criatura, long estaminaRestante) {
        if (criatura == null
                || criatura.getPosicion() == null
                || criatura.getAtaques() == null
                || criatura.getAtaques().isEmpty()) {
            return Optional.empty();
        }

        Posicion posicion = criatura.getPosicion();

        List<Ataque> disponibles = criatura.getAtaques().stream()
                .filter(ataque -> ataque != null
                        && ataque.getCosteEstamina() < estaminaRestante
                        && esCompatibleConPosicion(ataque, posicion))
                .toList();

        if (disponibles.isEmpty()) {
            return Optional.empty();
        }

        int indiceAleatorio = ThreadLocalRandom.current().nextInt(disponibles.size());
        return Optional.of(disponibles.get(indiceAleatorio));
    }

    private boolean esCompatibleConPosicion(Ataque ataque, Posicion posicion) {
        if (ataque.getModo() == Modo.SUBIDA_STAT) {
            return true;
        }

        return switch (posicion) {
            case DEFENSA -> tieneStatPositivo(ataque.getDefensa());
            case ATAQUE -> tieneStatPositivo(ataque.getAtaque());
        };
    }

    private boolean tieneStatPositivo(Stat stat) {
        if (stat == null) {
            return false;
        }
        double valor = stat.getValor() != null ? stat.getValor() : 0.0;
        double resquicio = stat.getResquicio() != null ? stat.getResquicio() : 0.0;
        return valor > 0.0 || resquicio > 0.0;
    }
}