package com.game.card.Application.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.Application.UseCase.ReglasUseCase;
import com.game.card.Application.UseCase.TipoUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Tipo;
import com.game.card.domain.value_object.CosteTipo;
import com.game.card.domain.value_object.NumeroElemento;
import com.game.card.infraestructure.repository.MazoRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class MazoService implements MazoUseCase {

    private final MazoRepository mazoRepository;
    private final ReglasUseCase reglasService;
    private final TipoUseCase tipoService;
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

        List<Criatura> equipo = generarEquipo(reglas, "mazo-atk");

        for (Criatura c : equipo) {
            c.setMazo(mazo);
        }
        mazo.setEquipo(equipo);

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

        List<Criatura> equipo = generarEquipo(reglas, "mazo-def");
        for (Criatura c : equipo) {
            c.setMazo(mazo);
        }
        mazo.setEquipo(equipo);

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

        List<Criatura> equipo = generarEquipo(reglas, "mazo-equ");
        for (Criatura c : equipo) {
            c.setMazo(mazo);
        }
        mazo.setEquipo(equipo);

        mazoRepository.save(mazo);
    }

    private List<Criatura> generarEquipo(Reglas reglas, String tipoMazo) {
        List<Criatura> equipo = new ArrayList<>();

        List<Long> idsExcluidos = new ArrayList<>();
        long costeTotalAcumulado = 0;

        int numTipos = reglas.getElementosCriatura().size();
        long presupuestoPorTipoBase = reglas.getCosteTotal() / numTipos;

        Map<Tipo, Long> costeAcumuladoPorTipo = new HashMap<>();
        Map<Tipo, Integer> conteoCartasPorTipo = new HashMap<>();

        for (NumeroElemento ne : reglas.getElementosCriatura()) {
            costeAcumuladoPorTipo.put(ne.tipo(), 0L);
            conteoCartasPorTipo.put(ne.tipo(), 0);
        }

        int maxCartas = reglas.getCartasDistintas().intValue();

        while (equipo.size() < maxCartas) {
            boolean cartaAgregada = false;

            List<NumeroElemento> tiposOrdenados = new ArrayList<>(reglas.getElementosCriatura());
            tiposOrdenados.sort((a, b) -> {
                boolean aCumplido = conteoCartasPorTipo.get(a.tipo()) >= a.numero();
                boolean bCumplido = conteoCartasPorTipo.get(b.tipo()) >= b.numero();
                return Boolean.compare(aCumplido, bCumplido);
            });

            for (NumeroElemento ne : tiposOrdenados) {
                if (equipo.size() >= maxCartas)
                    break;

                Tipo tipoActual = ne.tipo();
                long costeActualTipo = costeAcumuladoPorTipo.get(tipoActual);

                long presupuestoGlobalRestante = reglas.getCosteTotal() - costeTotalAcumulado;
                long presupuestoTipoRestante = presupuestoPorTipoBase - costeActualTipo;

                boolean haCumplidoMinimo = conteoCartasPorTipo.get(tipoActual) >= ne.numero();

                long valorMax = haCumplidoMinimo
                        ? presupuestoGlobalRestante
                        : Math.min(presupuestoGlobalRestante, presupuestoTipoRestante);

                if (valorMax <= 0)
                    continue;

                Optional<Criatura> criaturaOpt = Optional.empty();

                if (tipoMazo.equals("mazo-atk")) {
                    criaturaOpt = criaturaService.obtenerMejorAtaque(valorMax, idsExcluidos, tipoActual);
                } else if (tipoMazo.equals("mazo-def")) {
                    criaturaOpt = criaturaService.obtenerMejorDefensa(valorMax, idsExcluidos, tipoActual);
                } else if (tipoMazo.equals("mazo-equ")) {
                    criaturaOpt = criaturaService.obtenerMejorValor(valorMax, idsExcluidos, tipoActual);
                    if (criaturaOpt.isEmpty()) {
                        criaturaOpt = criaturaService.obtenerMejorAtaque(valorMax, idsExcluidos, tipoActual);
                    }
                }

                if (criaturaOpt.isPresent()) {
                    Criatura c = criaturaOpt.get();
                    equipo.add(c);
                    idsExcluidos.add(c.getId());

                    costeTotalAcumulado += c.getValor();
                    costeAcumuladoPorTipo.put(tipoActual, costeActualTipo + c.getValor());
                    conteoCartasPorTipo.put(tipoActual, conteoCartasPorTipo.get(tipoActual) + 1);

                    cartaAgregada = true;
                }
            }

            if (!cartaAgregada) {
                break;
            }
        }

        return equipo;
    }

    @Override
    public List<Mazo> obtenerMazosPorRegla(Reglas reglas) {
        return mazoRepository.findByReglasId(reglas.getId());
    }
}
