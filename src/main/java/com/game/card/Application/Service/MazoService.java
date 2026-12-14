package com.game.card.Application.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Tipo;
import com.game.card.domain.value_object.CosteTipo;
import com.game.card.infraestructure.repository.MazoRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class MazoService implements MazoUseCase {

    private final MazoRepository mazoRepository;
    private final CriaturaUseCase criaturaService;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        mazoRepository.deleteById(id);
    }

    @Override
    public Mazo actualizar(Mazo mazo) {
        if (mazo == null) {
            throw new ResourceNotFoundException("Mazo");
        }
        validarExiste(mazo.getId());
        return mazoRepository.save(mazo);
    }

    @Override
    public Optional<Mazo> obtenerPorId(long id) {
        return mazoRepository.findById(id);
    }

    @Override
    public List<Mazo> obtenerTodos() {
        return mazoRepository.findAll();
    }

    public void duplicarMazo(Mazo mazo) {
        Mazo newMazo = new Mazo();
        String nombre = mazo.getNombre();
        List<Criatura> equipo = new ArrayList<>(mazo.getEquipo());
        newMazo.setEquipo(equipo);
        newMazo.setNombre(construirNombre(nombre));
        newMazo.setReglas(mazo.getReglas());

        mazoRepository.save(newMazo);
    }

    private String construirNombre(String nombre) {
        Optional<Mazo> mazo = mazoRepository.findByNombre(nombre);

        while (!mazo.isEmpty()) {
            nombre = "Copia de " + nombre;
            mazo = mazoRepository.findByNombre(nombre);
        }
        
        return "Copia de " + nombre;
    }

    private void validarExiste(long id) {
        mazoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mazo", id));
    }

    @Override
    public void construirMazoAtk(Reglas reglas) {
        String nombreMazo = "mazo-atk-" + reglas.getNombre();
        if (mazoRepository.existsByNombreAllIgnoringCase(nombreMazo)) {
            return;
        }

        Mazo mazo = new Mazo();
        mazo.setNombre(nombreMazo);
        mazo.setReglas(reglas);
        mazo.setEquipo(generarEquipo(reglas, "atk"));
        mazo.setFecha(LocalDateTime.now());

        mazoRepository.save(mazo);
    }

    @Override
    public void construirMazoDef(Reglas reglas) {
        String nombreMazo = "mazo-def-" + reglas.getNombre();
        if (mazoRepository.existsByNombreAllIgnoringCase(nombreMazo)) {
            return;
        }

        Mazo mazo = new Mazo();
        mazo.setNombre(nombreMazo);
        mazo.setReglas(reglas);
        mazo.setFecha(LocalDateTime.now());

        mazo.setEquipo(generarEquipo(reglas, "def"));

        mazoRepository.save(mazo);
    }

    @Override
    public void construirMazoEqu(Reglas reglas) {
        String nombreMazo = "mazo-equ-" + reglas.getNombre();
        if (mazoRepository.existsByNombreAllIgnoringCase(nombreMazo)) {
            return;
        }

        Mazo mazo = new Mazo();
        mazo.setNombre(nombreMazo);
        mazo.setReglas(reglas);
        mazo.setFecha(LocalDateTime.now());

        mazo.setEquipo(generarEquipo(reglas, "equ"));

        mazoRepository.save(mazo);
    }

    private List<Criatura> generarEquipo(Reglas reglas, String tipoMazo) {
        List<Criatura> equipo = new ArrayList<>();
        Set<Long> idsExcluidos = new HashSet<>();

        long maxCartas = reglas.getCartasDistintas() != null
                ? reglas.getCartasDistintas()
                : Long.MAX_VALUE;

        List<CosteTipo> costeTipos = reglas.getElementosCriatura().stream()
                .map(ec -> new CosteTipo(
                        ec.tipo(),
                        reglas.getCosteTotal() / reglas.getElementosCriatura().size(),
                        ec.numero()))
                .toList();

        if (costeTipos.isEmpty()) {
            return equipo;
        }

        long costeTotalNoGastado = 0;

        for (CosteTipo ct : costeTipos) {
            long gastado = 0L;
            long minimo = ct.minimo();

            for (int i = 0; i < minimo && equipo.size() < maxCartas; i++) {
                int restantes = (int) (minimo - i);
                long valorMax = (ct.costeTotal() - gastado) / restantes;

                Optional<Criatura> c = obtenerMayorCriaturaPorStat(
                        tipoMazo, new ArrayList<>(idsExcluidos), ct.tipo(), valorMax);

                if (c.isEmpty())
                    break;

                Criatura criatura = c.get();
                if (!idsExcluidos.add(criatura.getId()))
                    continue;

                equipo.add(criatura);
                gastado += criatura.getValor();
            }

            costeTotalNoGastado += Math.max(0, ct.costeTotal() - gastado);
        }

        while (costeTotalNoGastado > 0 && equipo.size() < maxCartas) {
            Optional<Criatura> extra = obtenerMayorCriaturaPorStat(
                    tipoMazo, new ArrayList<>(idsExcluidos), null, costeTotalNoGastado);

            if (extra.isEmpty())
                break;

            Criatura c = extra.get();
            if (c.getValor() > costeTotalNoGastado)
                break;
            if (!idsExcluidos.add(c.getId()))
                break;

            equipo.add(c);
            costeTotalNoGastado -= c.getValor();
        }

        return equipo;
    }

    @Override
    public List<Mazo> obtenerMazosPorRegla(Reglas reglas) {
        return mazoRepository.findByReglasId(reglas.getId());
    }

    @Override
    public Set<Long> obtenerIdsCriaturasEnUso() {
        return mazoRepository.findIdsCriaturasEnUso();
    }

    private Optional<Criatura> obtenerMayorCriaturaPorStat(String stat,
            List<Long> idsExcluidos,
            Tipo tipo,
            Long valorMax) throws IllegalArgumentException {

        return switch (stat == null ? "" : stat.toLowerCase()) {
            case "atk" -> criaturaService.obtenerMejorAtaque(valorMax, idsExcluidos, tipo);
            case "def" -> criaturaService.obtenerMejorDefensa(valorMax, idsExcluidos, tipo);
            case "equ" -> criaturaService.obtenerMejorValor(valorMax, idsExcluidos, tipo);
            default -> throw new IllegalArgumentException("stat no válido: " + stat);
        };
    }

    @Override
    public void guardar(Mazo mazo) {
        if (mazo.getId() != 0 && mazoRepository.existsById(mazo.getId())) {
            throw new IllegalStateException("Ya existe un mazo con id " + mazo.getId());
        }
        if (mazoRepository.existsByNombreAllIgnoringCase(mazo.getNombre())) {
            throw new IllegalStateException(
                    "Ya existe un mazo con el nombre: " + mazo.getNombre());
        }
        mazoRepository.save(mazo);
    }

    public Optional<Mazo> elegirMazoBotIdoneo(Mazo mazo) {
        Reglas reglas = mazo.getReglas();

        List<Mazo> existentes = obtenerMazosBot(reglas);
        if (existentes.isEmpty()) {
            construirMazoAtk(reglas);
            construirMazoDef(reglas);
            construirMazoEqu(reglas);
        }
        final List<Mazo> mazosBot = existentes.isEmpty() ? obtenerMazosBot(reglas) : existentes;

        long vida = mazo.getEquipo().stream().mapToLong(c -> c.getVida() == null ? 0L : c.getVida()).sum();
        long def = mazo.getEquipo().stream().mapToLong(c -> c.getNivelDefensa()).sum();
        long atk = mazo.getEquipo().stream().mapToLong(c -> c.getNivelAtaque()).sum();

        String prefijoElegido;
        if (vida >= def && vida >= atk) {
            prefijoElegido = "mazo-equ";
        } else if (def >= atk) {
            prefijoElegido = "mazo-atk";
        } else {
            prefijoElegido = "mazo-def";
        }

        return mazosBot.stream()
                .filter(mb -> mb.getNombre().toLowerCase().startsWith(prefijoElegido))
                .findFirst()
                .or(() -> mazosBot.stream().findFirst());
    }

    private List<Mazo> obtenerMazosBot(Reglas reglas) {
        List<String> prefijosBots = List.of("mazo-atk", "mazo-def", "mazo-equ");
        return obtenerMazosPorRegla(reglas).stream()
                .filter(mb -> prefijosBots.stream()
                        .anyMatch(p -> mb.getNombre().toLowerCase().startsWith(p)))
                .toList();
    }

    public void ramdomizarMazo(Mazo mazo) {
        Collections.shuffle(mazo.getEquipo());
    }
}
