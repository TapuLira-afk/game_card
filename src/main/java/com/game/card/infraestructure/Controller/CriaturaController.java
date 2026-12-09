package com.game.card.infraestructure.Controller;

import com.game.card.Application.UseCase.AtaqueUseCase;
import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.Application.UseCase.ImagenUseCase;
import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.Application.UseCase.TipoUseCase;
import com.game.card.domain.model.Ataque;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Tipo;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequiredArgsConstructor
public class CriaturaController {

    private final CriaturaUseCase criaturaService;
    private final TipoUseCase tipoService;
    private final ImagenUseCase imagenService;
    private final AtaqueUseCase ataqueService;
    private final MazoUseCase mazoService;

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
        model.addAttribute("idsEnUso", mazoService.obtenerIdsCriaturasEnUso());

        return "cartas";
    }

    @GetMapping("/cartas/{id}/editar")
    public String updateCriatura(@PathVariable Long id, Model model, RedirectAttributes ra) {

        Optional<Criatura> opt = criaturaService.obtenerPorId(id);
        List<String> imgsDefault = imagenService.obtenerCriaturasDefault();
        if (opt.isEmpty()) {
            ra.addFlashAttribute("mensajeError", "No existe la criatura con id " + id);
            return "redirect:/cartas";
        }

        model.addAttribute("criatura", opt.get());
        model.addAttribute("tipos", tipoService.obtenerTodos());
        model.addAttribute("imgsDefault", imgsDefault);
        model.addAttribute("ataquesRangoBajo", ataqueService.obtenerRangoBajo());
        model.addAttribute("ataquesRangoMedio", ataqueService.obtenerRangoMedio());
        model.addAttribute("ataquesRangoAlto", ataqueService.obtenerRangoAlto());

        return "formulario-carta";
    }

    @PostMapping("/cartas/{id}/editar")
    public String postUpdateCriatura(@PathVariable Long id,
            @Valid @ModelAttribute("criatura") Criatura criatura,
            BindingResult result,
            @RequestParam(value = "imagenArchivo", required = false) MultipartFile imagenArchivo,
            @RequestParam(value = "ataque.id", required = false) Long ataqueId,
            @RequestParam(value = "ataqueMedio.id", required = false) Long ataqueMedioId,
            @RequestParam(value = "ataqueAlto.id", required = false) Long ataqueAltoId,

            Model model,
            RedirectAttributes ra) {

        criatura.setId(id);

        List<Ataque> ataquesSeleccionados = new ArrayList<>();
        if (ataqueId != null)
            ataquesSeleccionados.add(ataqueService.obtenerPorId(ataqueId).orElse(null));
        if (ataqueMedioId != null)
            ataquesSeleccionados.add(ataqueService.obtenerPorId(ataqueMedioId).orElse(null));
        if (ataqueAltoId != null)
            ataquesSeleccionados.add(ataqueService.obtenerPorId(ataqueAltoId).orElse(null));

        criatura.setAtaques(ataquesSeleccionados);

        if (result.hasErrors()) {
            model.addAttribute("errores", result.getAllErrors());
            model.addAttribute("tipos", tipoService.obtenerTodos());
            model.addAttribute("imgsDefault", imagenService.obtenerCriaturasDefault());
            model.addAttribute("ataquesRangoBajo", ataqueService.obtenerRangoBajo());
            model.addAttribute("ataquesRangoMedio", ataqueService.obtenerRangoMedio());
            model.addAttribute("ataquesRangoAlto", ataqueService.obtenerRangoAlto());

            return "formulario-carta";
        }

        try {
            Criatura actual = criaturaService.obtenerPorId(id)
                    .orElseThrow(() -> new IllegalStateException(
                            "No existe la criatura con id " + id));

            if (imagenArchivo != null && !imagenArchivo.isEmpty()) {
                String imagenNueva = imagenService.guardarCriatura(imagenArchivo);
                imagenService.borrarCriatura(actual.getUrlImg());
                criatura.setUrlImg(imagenNueva);
            } else {
                criatura.setUrlImg(actual.getUrlImg());
            }

            log.atDebug();
            criaturaService.actualizar(criatura);
            ra.addFlashAttribute("mensajeExito", "Criatura actualizada: " + criatura.getNombre());

        } catch (IllegalStateException | IllegalArgumentException e) {
            log.warn("No se pudo editar criatura {}: {}", id, e.getMessage());
            model.addAttribute("mensajeError", e.getMessage());
            model.addAttribute("errores", result.getAllErrors());
            model.addAttribute("tipos", tipoService.obtenerTodos());
            model.addAttribute("imgsDefault", imagenService.obtenerCriaturasDefault());
            model.addAttribute("ataquesRangoBajo", ataqueService.obtenerRangoBajo());
            model.addAttribute("ataquesRangoMedio", ataqueService.obtenerRangoMedio());
            model.addAttribute("ataquesRangoAlto", ataqueService.obtenerRangoAlto());
            return "formulario-carta";
        } catch (Exception e) {
            log.error("Error inesperado editando criatura {}", id, e);
            ra.addFlashAttribute("mensajeError", "No se pudo editar la criatura.");
            return "redirect:/cartas/" + id + "/editar";
        }

        return "redirect:/cartas";
    }

    @PostMapping("/cartas/{id}/eliminar")
    public String deleteCriatura(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Criatura eliminada = criaturaService.obtenerPorId(id)
                    .orElseThrow(() -> new IllegalStateException(
                            "No existe la criatura con id " + id));

            criaturaService.eliminar(id);
            imagenService.borrarCriatura(eliminada.getUrlImg());

            ra.addFlashAttribute("mensajeExito", "Criatura eliminada: " + eliminada.getNombre());
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("mensajeError", e.getMessage());
        } catch (Exception e) {
            log.error("Error eliminando criatura {}", id, e);
            ra.addFlashAttribute("mensajeError", "No se pudo eliminar la criatura.");
        }
        return "redirect:/cartas";
    }

    @GetMapping("/cartas/nueva")
    public String nuevaCriatura(Model model) {
        List<String> imgsDefault = imagenService.obtenerCriaturasDefault();
        model.addAttribute("criatura", new Criatura());
        model.addAttribute("tipos", tipoService.obtenerTodos());
        model.addAttribute("imgsDefault", imgsDefault);
        model.addAttribute("ataquesRangoBajo", ataqueService.obtenerRangoBajo());
        model.addAttribute("ataquesRangoMedio", ataqueService.obtenerRangoMedio());
        model.addAttribute("ataquesRangoAlto", ataqueService.obtenerRangoAlto());

        return "formulario-carta";
    }

    @PostMapping("/cartas/nueva")
    public String postNuevaCriatura(@Valid @ModelAttribute("criatura") Criatura criatura,
            BindingResult result,
            @RequestParam(value = "imagenArchivo", required = false) MultipartFile imagenArchivo,
            @RequestParam(value = "ataque.id", required = false) Long ataqueId,
            @RequestParam(value = "ataqueMedio.id", required = false) Long ataqueMedioId,
            @RequestParam(value = "ataqueAlto.id", required = false) Long ataqueAltoId,

            Model model,
            RedirectAttributes ra) {
        List<Ataque> ataquesSeleccionados = new ArrayList<>();
        if (ataqueId != null)
            ataquesSeleccionados.add(ataqueService.obtenerPorId(ataqueId).orElse(null));
        if (ataqueMedioId != null)
            ataquesSeleccionados.add(ataqueService.obtenerPorId(ataqueMedioId).orElse(null));
        if (ataqueAltoId != null)
            ataquesSeleccionados.add(ataqueService.obtenerPorId(ataqueAltoId).orElse(null));

        criatura.setAtaques(ataquesSeleccionados);

        if (result.hasErrors()) {
            model.addAttribute("errores", result.getAllErrors());
            model.addAttribute("tipos", tipoService.obtenerTodos());
            model.addAttribute("imgsDefault", imagenService.obtenerCriaturasDefault());
            model.addAttribute("ataquesRangoBajo", ataqueService.obtenerRangoBajo());
            model.addAttribute("ataquesRangoMedio", ataqueService.obtenerRangoMedio());
            model.addAttribute("ataquesRangoAlto", ataqueService.obtenerRangoAlto());
            return "formulario-carta";
        }

        try {
            if (imagenArchivo != null && !imagenArchivo.isEmpty()) {
                criatura.setUrlImg(imagenService.guardarCriatura(imagenArchivo));
            } else {
                criatura.setUrlImg(
                        imagenService.imagenDefecto(criatura.getTipo().getEstilo()));
            }

            criaturaService.crear(criatura);
            ra.addFlashAttribute("mensajeExito", "Criatura creada: " + criatura.getNombre());

        } catch (IllegalStateException | IllegalArgumentException e) {
            log.warn("No se pudo crear criatura {}: {}", criatura.getNombre(), e.getMessage());
            model.addAttribute("mensajeError", e.getMessage());
            model.addAttribute("tipos", tipoService.obtenerTodos());
            model.addAttribute("imgsDefault", imagenService.obtenerCriaturasDefault());
            model.addAttribute("ataquesRangoBajo", ataqueService.obtenerRangoBajo());
            model.addAttribute("ataquesRangoMedio", ataqueService.obtenerRangoMedio());
            model.addAttribute("ataquesRangoAlto", ataqueService.obtenerRangoAlto());
            return "formulario-carta";
        } catch (Exception e) {
            log.error("Error inesperado creando criatura {}", criatura.getNombre(), e);
            ra.addFlashAttribute("mensajeError", "No se pudo crear la criatura.");
            return "redirect:/cartas/nueva";
        }

        return "redirect:/cartas";
    }
}
