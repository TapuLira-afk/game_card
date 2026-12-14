package com.game.card.infraestructure.Controller;

import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.Application.UseCase.ReglasUseCase;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.value_object.NumeroElemento;

import jakarta.validation.Valid;

import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class MazoController {
    private static final List<String> PREFIJOS_BOTS = List.of("mazo-atk", "mazo-def", "mazo-equ");
    private final MazoUseCase mazoService;
    private final ReglasUseCase reglasService;
    private final CriaturaUseCase criaturaService;

    // ══════════════════════════════════════════════════════════════
    // GET
    // ══════════════════════════════════════════════════════════════
    @GetMapping("/mazos")
    public String getMazo(@RequestParam(defaultValue = "corta") String tipoRegla, Model model) {
        Reglas reglas = switch (tipoRegla.toLowerCase()) {
            case "media" -> reglasService.crearReglasPartidaMedia();
            case "larga" -> reglasService.crearReglasPartidaLarga();
            default -> reglasService.crearReglasPartidaCorta();
        };

        Predicate<Mazo> esMazoBot = mazo -> PREFIJOS_BOTS.stream()
                .anyMatch(prefijo -> mazo.getNombre().toLowerCase().startsWith(prefijo));

        Map<Boolean, List<Mazo>> mazos = mazoService.obtenerMazosPorRegla(reglas).stream()
                .collect(Collectors.partitioningBy(esMazoBot));

        if (mazos.get(true).isEmpty()) {
            mazoService.construirMazoAtk(reglas);
            mazoService.construirMazoDef(reglas);
            mazoService.construirMazoEqu(reglas);

            mazos = mazoService.obtenerMazosPorRegla(reglas).stream()
                    .collect(Collectors.partitioningBy(esMazoBot));
        }

        model.addAttribute("reglas", reglas);
        model.addAttribute("mazosBot", mazos.get(true));
        model.addAttribute("mazos", mazos.get(false));

        return "mazos";
    }

    @GetMapping("/mazo/nueva")
    public String getFormularioMazo(@RequestParam(defaultValue = "desc") String orden, Model model) {
        Mazo mazo = new Mazo();
        mazo.setReglas(new Reglas());
        model.addAttribute("mazo", mazo);
        cargarFormulario(model, orden);
        return "formulario-mazo";
    }

    @GetMapping("/mazo/{id}/editar")
    public String getEditarMazo(@RequestParam(defaultValue = "desc") String orden, @PathVariable long id, Model model,
            RedirectAttributes ra) {
        Optional<Mazo> mazo = mazoService.obtenerPorId(id);

        if (mazo.isEmpty()) {
            ra.addFlashAttribute("mensajeError", "El mazo no existe.");
            return "redirect:/mazos";
        }

        model.addAttribute("mazo", mazo.get());
        cargarFormulario(model, orden);
        return "formulario-mazo";
    }

    // ══════════════════════════════════════════════════════════════
    // POST
    // ══════════════════════════════════════════════════════════════

    @PostMapping("/mazo/nueva")
    public String postFormularioMazo(@RequestParam(defaultValue = "desc") String orden,
            @Valid @ModelAttribute("mazo") Mazo mazo,
            BindingResult result,
            Model model) {

        validarFormulario(mazo, result);

        if (result.hasErrors()) {
            cargarFormulario(model, orden);
            return "formulario-mazo";
        }

        mazoService.guardar(mazo);
        return "redirect:/mazos";
    }

    @PostMapping("/mazos/{id}/eliminar")
    public String deleteMazo(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Mazo eliminada = mazoService.obtenerPorId(id)
                    .orElseThrow(() -> new IllegalStateException(
                            "No existe el mazo con id " + id));

            mazoService.eliminar(id);
            ra.addFlashAttribute("mensajeExito", "Mazo eliminado: " + eliminada.getNombre());
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("mensajeError", e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("mensajeError", "No se pudo eliminar el mazo.");
        }
        return "redirect:/mazos";
    }

    @PostMapping("/mazos/{id}/duplicar")
    public String duplicarMazo(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Mazo duplicado = mazoService.obtenerPorId(id)
                    .orElseThrow(() -> new IllegalStateException(
                            "No existe el mazo con id " + id));

            mazoService.duplicarMazo(duplicado);

            ra.addFlashAttribute("mensajeExito", "Mazo duplicado: " + duplicado.getNombre());
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("mensajeError", e.getMessage());
        }
        
        return "redirect:/mazos";
    }

    @PostMapping("/mazo/{id}/editar")
    public String postEditarMazo(
            @PathVariable long id,
            @RequestParam(defaultValue = "desc") String orden,
            @Valid @ModelAttribute("mazo") Mazo mazo,
            BindingResult result,
            Model model,
            RedirectAttributes ra) {

        Optional<Mazo> original = mazoService.obtenerPorId(id);

        if (original.isEmpty()) {
            ra.addFlashAttribute("mensajeError", "No se puede editar ese mazo.");
            return "redirect:/mazos";
        }

        mazo.setId(id);

        validarFormulario(mazo, result);

        if (result.hasErrors()) {
            cargarFormulario(model, orden);
            return "formulario-mazo";
        }

        mazoService.actualizar(mazo);

        ra.addFlashAttribute("mensajeExito", "Mazo «" + mazo.getNombre() + "» actualizado.");
        return "redirect:/mazos";
    }

    // ══════════════════════════════════════════════════════════════
    // Helpers
    // ══════════════════════════════════════════════════════════════

    private void cargarFormulario(Model model, String orden) {
        model.addAttribute("reglas", List.of(
                reglasService.crearReglasPartidaCorta(),
                reglasService.crearReglasPartidaMedia(),
                reglasService.crearReglasPartidaLarga()));
        model.addAttribute("orden", orden);
        model.addAttribute("criaturas", criaturaService.obtenerTodosOrdenadorPorValor(orden));
    }

    private void validarFormulario(Mazo mazo, BindingResult result) {
        if (mazo.getReglas() == null) {
            mazo.setReglas(new Reglas());
        }

        Optional<Reglas> reglasOpt = reglasService.obtenerPorId(mazo.getReglas().getId());
        if (reglasOpt.isEmpty()) {
            result.rejectValue("reglas.id", "mazo.reglas.obligatoria", "Debes escoger una regla.");
            return;
        }
        Reglas reglas = reglasOpt.get();

        Map<Long, Criatura> deduplicadas = new LinkedHashMap<>();
        for (Criatura c : mazo.getEquipo()) {
            if (c == null) {
                continue;
            }
            criaturaService.obtenerPorId(c.getId())
                    .ifPresent(encontrada -> deduplicadas.putIfAbsent(encontrada.getId(), encontrada));
        }
        List<Criatura> cartas = new ArrayList<>(deduplicadas.values());

        mazo.setReglas(reglas);
        mazo.setEquipo(new ArrayList<>(cartas));

        if (cartas.size() != reglas.getCartasDistintas().intValue()) {
            result.rejectValue("equipo", "mazo.equipo.cantidad",
                    "Debes marcar exactamente " + reglas.getCartasDistintas()
                            + " cartas distintas (has marcado " + cartas.size() + ").");
        }

        long coste = cartas.stream().mapToLong(c -> c.getValor()).sum();
        if (coste > reglas.getCosteTotal()) {
            result.rejectValue("equipo", "mazo.equipo.coste",
                    "Coste total superado: el máximo es " + reglas.getCosteTotal()
                            + " y tu equipo suma " + coste + ".");
        }

        for (NumeroElemento req : reglas.getElementosCriatura()) {
            long recuento = cartas.stream()
                    .filter(c -> Objects.equals(c.getTipo().getId(), req.tipo().getId()))
                    .count();

            if (recuento < req.numero()) {
                result.rejectValue("equipo", "mazo.equipo.elemento",
                        "Necesitas al menos " + req.numero() + " cartas de "
                                + req.tipo().getNombre().toLowerCase()
                                + " (tienes " + recuento + ").");
            }
        }
    }
}
