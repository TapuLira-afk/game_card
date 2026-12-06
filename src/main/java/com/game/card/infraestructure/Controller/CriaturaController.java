package com.game.card.infraestructure.Controller;

import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.Application.UseCase.TipoUseCase;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Tipo;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequiredArgsConstructor
public class CriaturaController {

    private final CriaturaUseCase criaturaService;
    private final TipoUseCase tipoService;

    @GetMapping({ "/", "/inicio" })
    public String getIndex(Model model) {
        List<Criatura> criaturasTipos = criaturaService.obtenerTopCriaturasTipos();
        model.addAttribute("criaturasTipos", criaturasTipos);

        return "inicio";
    }

    @GetMapping({ "/cartas" })
    public String getCartas(
            @RequestParam(required = false, defaultValue = "0") Long pagina,
            @RequestParam(required = false, defaultValue = "") String tipo,
            Model model) {

        Page<Criatura> criaturas = tipo.isEmpty() ? criaturaService.obtenerTodosPage(
                pagina)
                : criaturaService.obtenerPorTipoPage(tipoService.obtenerPorNombre(tipo), pagina);

        List<Tipo> tipos = tipoService.obtenerTodos();

        model.addAttribute("criaturas", criaturas.getContent());
        model.addAttribute("pagina", criaturas);
        model.addAttribute("total", criaturas.getNumberOfElements());
        model.addAttribute("tipo", tipo);
        model.addAttribute("tipos", tipos);

        return "cartas";
    }

    @GetMapping("/cartas/{id}/editar")
    public String updateCriatura(@PathVariable Long id, Model model) {
        try {
            model.addAttribute("criatura", criaturaService.obtenerPorId(id));
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        return "formulario-carta";
    }

    @PostMapping("/cartas/{id}/editar")
    public String postUpdateCriatura(@PathVariable Long id,
            @Valid @ModelAttribute("criatura") Criatura criatura,
            BindingResult result, RedirectAttributes ra) {

        if (result.hasErrors()) {
            return "formulario-carta";
        }

        try {
            criaturaService.actualizar(criatura);
            ra.addFlashAttribute("mensajeExito", "Criatura actualizada: " + criatura.getNombre());
        } catch (Exception e) {
            log.error(e.getMessage());
            ra.addFlashAttribute("mensajeError", "No se pudo editar la criatura.");
        }

        return "redirect:/cartas";
    }

    @PostMapping("/cartas/{id}/eliminar")
    public String deleteCriatura(@PathVariable Long id, RedirectAttributes ra) {
        try {
            criaturaService.eliminar(id);
            Criatura eliminada = criaturaService.obtenerPorId(id).get();
            ra.addFlashAttribute("mensajeExito", "Criatura eliminada: " + eliminada.getNombre());
        } catch (Exception e) {
            log.error("Error eliminando criatura {}", id, e);
            ra.addFlashAttribute("mensajeError", "No se pudo eliminar la criatura.");
        }
        return "redirect:/cartas";
    }

    @GetMapping("/cartas/nueva")
    public String nuevaCriatura(Model model) {
        model.addAttribute("criatura", new Criatura());
        model.addAttribute("tipos", tipoService.obtenerTodos());
        return "formulario-carta";
    }

    @PostMapping("/cartas/nueva")
    public String postIncidenciasNueva(@Valid @ModelAttribute("criatura") Criatura criatura,
            BindingResult result, RedirectAttributes ra) {

        if (result.hasErrors()) {
            return "formulario-carta";
        }

        try {
            criaturaService.crear(criatura);
            ra.addFlashAttribute("mensajeExito", "Criatura creada: " + criatura.getNombre());
        } catch (Exception e) {
            log.error("Error al crear criatura {}", criatura.getId(), e);
            ra.addFlashAttribute("mensajeError", "No se pudo eliminar la criatura.");
        }

        return "redirect:/cartas";
    }
}
