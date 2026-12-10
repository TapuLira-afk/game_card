package com.game.card.infraestructure.Controller;

import com.fasterxml.jackson.databind.ser.std.StdKeySerializers.Default;
import com.game.card.Application.UseCase.AtaqueUseCase;
import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.Application.UseCase.ImagenUseCase;
import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.Application.UseCase.TipoUseCase;
import com.game.card.domain.model.Ataque;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Tipo;
import com.game.card.infraestructure.validation.OnFormulario;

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
import org.springframework.validation.annotation.Validated;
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

    private static final String VISTA_FORM = "formulario-carta";
    private static final String[] RANGOS_ATAQUE = { "bajo", "medio", "alto" };

    private final CriaturaUseCase criaturaService;
    private final TipoUseCase tipoService;
    private final ImagenUseCase imagenService;
    private final AtaqueUseCase ataqueService;
    private final MazoUseCase mazoService;

    // ══════════════════════════════════════════════════════════════
    // GET
    // ══════════════════════════════════════════════════════════════

    @GetMapping({ "/", "/inicio" })
    public String getIndex(Model model) {
        model.addAttribute("criaturasTipos", criaturaService.obtenerTopCriaturasTipos());
        return "inicio";
    }

    @GetMapping("/cartas")
    public String getCartas(
            @RequestParam(required = false, defaultValue = "0") Long pagina,
            @RequestParam(required = false, defaultValue = "") String tipo,
            Model model) {

        Page<Criatura> criaturas = tipo.isEmpty()
                ? criaturaService.obtenerTodosPage(pagina)
                : criaturaService.obtenerPorTipoPage(tipoService.obtenerPorNombre(tipo), pagina);

        model.addAttribute("criaturas", criaturas.getContent());
        model.addAttribute("pagina", criaturas);
        model.addAttribute("total", criaturas.getNumberOfElements());
        model.addAttribute("tipo", tipo);
        model.addAttribute("tipos", tipoService.obtenerTodos());
        model.addAttribute("idsEnUso", mazoService.obtenerIdsCriaturasEnUso());
        return "cartas";
    }

    @GetMapping("/cartas/nueva")
    public String nuevaCriatura(Model model) {
        model.addAttribute("criatura", new Criatura());
        addFormAttributes(model);
        return VISTA_FORM;
    }

    @GetMapping("/cartas/{id}/editar")
    public String updateCriatura(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Criatura> opt = criaturaService.obtenerPorId(id);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("mensajeError", "No existe la criatura con id " + id);
            return "redirect:/cartas";
        }
        model.addAttribute("criatura", opt.get());
        addFormAttributes(model);
        return VISTA_FORM;
    }

    // ══════════════════════════════════════════════════════════════
    // POST
    // ══════════════════════════════════════════════════════════════

    @PostMapping("/cartas/nueva")
    public String postNuevaCriatura(
            @Validated({ Default.class, OnFormulario.class }) @ModelAttribute("criatura") Criatura criatura,
            @RequestParam(value = "imagenArchivo", required = false) MultipartFile imagenArchivo,
            @RequestParam(value = "ataque.id", required = false) Long ataqueId,
            @RequestParam(value = "ataqueMedio.id", required = false) Long ataqueMedioId,
            @RequestParam(value = "ataqueAlto.id", required = false) Long ataqueAltoId,
            Model model,
            BindingResult result,
            RedirectAttributes ra) {

        Tipo tipoReal = validarFormulario(criatura, result, ataqueId, ataqueMedioId, ataqueAltoId);
        if (result.hasErrors() || tipoReal == null) {
            return prepararFormularioConErrores(model, result);
        }

        try {
            criatura.setUrlImg(guardarOAsignarImagen(imagenArchivo, tipoReal.getNombre()));
            criaturaService.crear(criatura);
            ra.addFlashAttribute("mensajeExito", "Criatura creada: " + criatura.getNombre());
        } catch (IllegalStateException | IllegalArgumentException e) {
            log.warn("No se pudo crear criatura {}: {}", criatura.getNombre(), e.getMessage());
            model.addAttribute("mensajeError", e.getMessage());
            return prepararFormularioConErrores(model, result);
        } catch (Exception e) {
            log.error("Error inesperado creando criatura {}", criatura.getNombre(), e);
            model.addAttribute("mensajeError", "No se pudo crear la criatura.");
            return prepararFormularioConErrores(model, result);
        }

        return "redirect:/cartas";
    }

    @PostMapping("/cartas/{id}/editar")
    public String postUpdateCriatura(
            @PathVariable Long id,
            @Validated({ Default.class,
                    OnFormulario.class }) @ModelAttribute("criatura") Criatura criatura,
            BindingResult result,
            @RequestParam(value = "imagenArchivo", required = false) MultipartFile imagenArchivo,
            @RequestParam(value = "ataque.id", required = false) Long ataqueId,
            @RequestParam(value = "ataqueMedio.id", required = false) Long ataqueMedioId,
            @RequestParam(value = "ataqueAlto.id", required = false) Long ataqueAltoId,
            Model model,
            RedirectAttributes ra) {

        criatura.setId(id);
        Tipo tipoReal = validarFormulario(criatura, result, ataqueId, ataqueMedioId, ataqueAltoId);
        if (result.hasErrors() || tipoReal == null) {
            return prepararFormularioConErrores(model, result);
        }

        try {
            Criatura actual = criaturaService.obtenerPorId(id)
                    .orElseThrow(() -> new IllegalStateException(
                            "No existe la criatura con id " + id));

            criatura.setTipo(tipoReal);

            if (imagenArchivo != null && !imagenArchivo.isEmpty()) {
                String imagenNueva = imagenService.guardarCriatura(imagenArchivo);
                imagenService.borrarCriatura(actual.getUrlImg());
                criatura.setUrlImg(imagenNueva);
            } else {
                criatura.setUrlImg(actual.getUrlImg());
            }

            criaturaService.actualizar(criatura);
            ra.addFlashAttribute("mensajeExito", "Criatura actualizada: " + criatura.getNombre());
        } catch (IllegalStateException | IllegalArgumentException e) {
            log.warn("No se pudo editar criatura {}: {}", id, e.getMessage());
            model.addAttribute("mensajeError", e.getMessage());
            return prepararFormularioConErrores(model, result);
        } catch (Exception e) {
            log.error("Error inesperado editando criatura {}", id, e);
            model.addAttribute("mensajeError", "No se pudo editar la criatura.");
            return prepararFormularioConErrores(model, result);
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

    // ══════════════════════════════════════════════════════════════
    // Helpers
    // ══════════════════════════════════════════════════════════════

    private void addFormAttributes(Model model) {
        model.addAttribute("tipos", tipoService.obtenerTodos());
        model.addAttribute("imgsDefault", imagenService.obtenerCriaturasDefault());
        model.addAttribute("ataquesRangoBajo", ataqueService.obtenerRangoBajo());
        model.addAttribute("ataquesRangoMedio", ataqueService.obtenerRangoMedio());
        model.addAttribute("ataquesRangoAlto", ataqueService.obtenerRangoAlto());
    }

    private String prepararFormularioConErrores(Model model, BindingResult result) {
        model.addAttribute("errores", result.getAllErrors());
        addFormAttributes(model);
        return VISTA_FORM;
    }

    private Tipo validarFormulario(Criatura criatura, BindingResult result,
            Long ataqueId, Long ataqueMedioId, Long ataqueAltoId) {
        procesarAtaques(criatura, result, ataqueId, ataqueMedioId, ataqueAltoId);
        return procesarTipo(criatura, result);
    }

    private void procesarAtaques(Criatura criatura, BindingResult result,
            Long ataqueId, Long ataqueMedioId, Long ataqueAltoId) {
        Long[] ids = { ataqueId, ataqueMedioId, ataqueAltoId };
        List<Ataque> seleccionados = new ArrayList<>(ids.length);

        for (int i = 0; i < ids.length; i++) {
            String rango = RANGOS_ATAQUE[i];
            if (ids[i] == null) {
                result.rejectValue("ataques", "NotNull",
                        "Debes seleccionar un ataque de rango " + rango);
                continue;
            }
            Ataque atk = ataqueService.obtenerPorId(ids[i]).orElse(null);
            if (atk == null) {
                result.rejectValue("ataques", "NotNull",
                        "El ataque de rango " + rango + " no existe");
            } else {
                seleccionados.add(atk);
            }
        }
        criatura.setAtaques(seleccionados);
    }

    private Tipo procesarTipo(Criatura criatura, BindingResult result) {
        if (criatura.getTipo() == null || criatura.getTipo().getId() == null) {
            criatura.setTipo(null);
            result.rejectValue("tipo.id", "NotNull", "Debes seleccionar un elemento");
            return null;
        }
        Tipo tipoReal = tipoService.obtenerPorId(criatura.getTipo().getId()).orElse(null);
        if (tipoReal == null) {
            result.rejectValue("tipo.id", "NotNull", "El elemento seleccionado no existe");
        }
        return tipoReal;
    }

    private String guardarOAsignarImagen(MultipartFile imagenArchivo, String nombreTipo) {
        if (imagenArchivo != null && !imagenArchivo.isEmpty()) {
            return imagenService.guardarCriatura(imagenArchivo);
        }
        return imagenService.imagenDefecto(nombreTipo);
    }
}