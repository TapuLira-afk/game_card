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

    private static final int MAX_CARTAS_TABLERO = 3;

    private final RondasRepository rondasRepository;

    // ── CRUD ──────────────────────────────────────────────────────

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

    // ── BOT ──────────────────────────────────────────────────────

    @Override
    public void prepararRondaBot(Rondas ronda, int estamina) {
        simularRondaBot(ronda, estamina);
    }

    // ── JUEGO DE RONDA ────────────────────────────────────────────

    @Override
    public Rondas jugarRonda(Rondas rondaActual, int estamina) {
        if (rondaActual == null) {
            throw new IllegalStateException("No hay ronda actual.");
        }

        Rondas siguienteRonda = new Rondas();
        siguienteRonda.setPartida(rondaActual.getPartida());
        siguienteRonda.setNumeroRonda(rondaActual.getNumeroRonda() + 1);

        List<Tablero> locales = rondaActual.getTableroLocal() != null
                ? new ArrayList<>(rondaActual.getTableroLocal())
                : new ArrayList<>();
        List<Tablero> visitantes = rondaActual.getTableroVisitante() != null
                ? new ArrayList<>(rondaActual.getTableroVisitante())
                : new ArrayList<>();

        // ── Combate sobre la ronda ACTUAL ─────────────────────────
        int limite = Math.min(MAX_CARTAS_TABLERO, Math.min(locales.size(), visitantes.size()));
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

        // ⬇ NUEVO: calcular marcador de la ronda
        int vivosLocal = (int) locales.stream()
                .filter(t -> t != null && t.estado() == EstadoCriatura.VIVO)
                .count();
        int vivosVisitante = (int) visitantes.stream()
                .filter(t -> t != null && t.estado() == EstadoCriatura.VIVO)
                .count();

        rondaActual.setMarcLocal(vivosLocal);
        rondaActual.setMarcVisitante(vivosVisitante);

        // ⬇ NUEVO: actualizar contadores acumulados de la partida
        Partida partida = rondaActual.getPartida();
        if (vivosLocal > vivosVisitante) {
            partida.setMarcLocal(partida.getMarcLocal() + 1);
        } else if (vivosVisitante > vivosLocal) {
            partida.setMarcVisitante(partida.getMarcVisitante() + 1);
        } else {
            partida.setRondasEmpatadas(partida.getRondasEmpatadas() + 1);
        }

        // ── Supervivientes del jugador pasan a la siguiente ronda ──
        List<Tablero> supervivientesLocal = new ArrayList<>();
        for (Tablero t : locales) {
            if (t != null && t.criatura() != null
                    && t.estado() == EstadoCriatura.VIVO
                    && t.criatura().getVida() != null
                    && t.criatura().getVida() > 0) {
                supervivientesLocal.add(t);
            }
        }

        // ── Copia de barajas ──────────────────────────────────────
        List<Criatura> barajaLocalNueva = rondaActual.getBarajaLocal() != null
                ? new ArrayList<>(rondaActual.getBarajaLocal())
                : new ArrayList<>();
        List<Criatura> barajaVisitanteNueva = rondaActual.getBarajaVisitante() != null
                ? new ArrayList<>(rondaActual.getBarajaVisitante())
                : new ArrayList<>();

        // ⬇ NUEVO: auto-rellenar tablero local desde la baraja hasta 3
        while (supervivientesLocal.size() < MAX_CARTAS_TABLERO && !barajaLocalNueva.isEmpty()) {
            Criatura c = barajaLocalNueva.remove(0);
            if (c.getVida() == null || c.getVida() <= 0) {
                continue; // descarta criaturas muertas
            }
            c.setPosicion(Posicion.aleatoria());
            supervivientesLocal.add(new Tablero(c, EstadoCriatura.VIVO, null));
        }

        siguienteRonda.setTableroLocal(supervivientesLocal);
        siguienteRonda.setBarajaLocal(barajaLocalNueva);
        siguienteRonda.setBarajaVisitante(barajaVisitanteNueva);

        // ── El bot saca cartas nuevas para la SIGUIENTE ronda ────
        siguienteRonda.setTableroVisitante(new ArrayList<>());
        simularRondaBot(siguienteRonda, estamina);

        return siguienteRonda;
    }

    // ── SUBIDA DE STAT ────────────────────────────────────────────

    private void aplicarSubidaStat(Tablero casilla) {
        if (casilla == null || casilla.criatura() == null || casilla.ataqueRealizado() == null) {
            return;
        }
        Ataque ataque = casilla.ataqueRealizado();
        if (ataque.getModo() != Modo.SUBIDA_STAT) {
            return;
        }

        Criatura criatura = casilla.criatura();
        if (ataque.getAtaque() != null
                && ataque.getAtaque().getValor() != null
                && ataque.getAtaque().getValor() > 0) {
            int incrementoAtaque = ataque.getAtaque().getValor().intValue();
            criatura.setNivelAtaque(criatura.getNivelAtaque() + incrementoAtaque);
        }
        if (ataque.getDefensa() != null
                && ataque.getDefensa().getValor() != null
                && ataque.getDefensa().getValor() > 0) {
            int incrementoDefensa = ataque.getDefensa().getValor().intValue();
            criatura.setNivelDefensa(criatura.getNivelDefensa() + incrementoDefensa);
        }
    }

    // ── DEFENSA ──────────────────────────────────────────────────

    private double calcularDefensa(Tablero casilla) {
        if (casilla == null || casilla.criatura() == null || casilla.ataqueRealizado() == null) {
            return 0.0;
        }
        Ataque ataque = casilla.ataqueRealizado();
        if (ataque.getModo() == Modo.SUBIDA_STAT
                || casilla.criatura().getPosicion() != Posicion.DEFENSA) {
            return 0.0;
        }

        Criatura criatura = casilla.criatura();
        double defBase = (ataque.getDefensa() != null && ataque.getDefensa().getValor() != null)
                ? ataque.getDefensa().getValor()
                : 0.0;

        if (defBase <= 0.0) {
            return 0.0;
        }

        if (ataque.getDefensa() != null
                && ataque.getDefensa().getResquicio() != null
                && ataque.getDefensa().getResquicio() > 0.0) {
            double vidaRestante = criatura.getVida()
                    - (ataque.getDefensa().getResquicio() * criatura.getVida() / 100.0);
            criatura.setVida(Math.max(0L, Math.round(vidaRestante)));
        }

        return defBase * criatura.getNivelDefensa() / 100.0;
    }

    // ── ATAQUE Y DAÑO ────────────────────────────────────────────

    private void aplicarAtaqueYDanio(Tablero atacante, Tablero objetivo, double defensaObjetivo) {
        if (atacante == null || objetivo == null
                || atacante.criatura() == null || objetivo.criatura() == null
                || atacante.ataqueRealizado() == null) {
            return;
        }

        Ataque ataque = atacante.ataqueRealizado();
        if (ataque.getModo() == Modo.SUBIDA_STAT
                || atacante.criatura().getPosicion() != Posicion.ATAQUE) {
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

        if (ataque.getAtaque() != null
                && ataque.getAtaque().getResquicio() != null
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

    // ── ESTADOS ──────────────────────────────────────────────────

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

    // ── SIMULACIÓN DEL BOT ───────────────────────────────────────

    private void simularRondaBot(Rondas rondas, int estamina) {
        List<Criatura> baraja = rondas.getBarajaVisitante();
        if (baraja == null || baraja.isEmpty()) {
            return;
        }

        List<Tablero> tableroVisitante = rondas.getTableroVisitante();
        if (tableroVisitante == null) {
            tableroVisitante = new ArrayList<>();
            rondas.setTableroVisitante(tableroVisitante);
        }

        // El bot no supera MAX_CARTAS_TABLERO en tablero
        int espacio = Math.max(0, MAX_CARTAS_TABLERO - tableroVisitante.size());
        int aSacar = Math.min(espacio, baraja.size());
        if (aSacar <= 0) {
            return;
        }

        int estaminaRest = estamina;
        Random random = new Random();

        for (int i = 0; i < aSacar; i++) {
            int idx = random.nextInt(baraja.size());
            Criatura c = baraja.remove(idx);

            c.setPosicion(Posicion.aleatoria());

            Optional<Ataque> ataque = elegirAtaqueAleatorio(c, estaminaRest);

            if (ataque.isPresent()) {
                estaminaRest -= ataque.get().getCosteEstamina();
                tableroVisitante.add(new Tablero(c, EstadoCriatura.VIVO, ataque.get()));
            } else {
                c.setPosicion(Posicion.DEFENSA);
                tableroVisitante.add(new Tablero(c, EstadoCriatura.VIVO, null));
            }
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
                .filter(a -> a != null
                        && a.getCosteEstamina() <= estaminaRestante
                        && esCompatibleConPosicion(a, posicion))
                .toList();

        if (disponibles.isEmpty()) {
            return Optional.empty();
        }

        int indice = ThreadLocalRandom.current().nextInt(disponibles.size());
        return Optional.of(disponibles.get(indice));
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
