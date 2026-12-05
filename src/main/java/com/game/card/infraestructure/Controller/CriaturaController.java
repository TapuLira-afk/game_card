package com.game.card.infraestructure.Controller;

import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.domain.model.Criatura;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller de VISTAS (HTML).
 *
 * <p>Sirve la página de inicio en la raíz {@code /} para que las rutas
 * relativas del template ({@code css/creature-nexus.css},
 * {@code img/tipos/fuego.webp}, …) se resuelvan correctamente
 * contra el contexto raíz de Spring Boot, que sirve
 * {@code src/main/resources/static/**} en {@code /}.</p>
 *
 * <p>Las APIs REST de criaturas deben vivir en otro
 * {@code @RestController} con prefijo {@code /api/criaturas}.</p>
 */
@Controller
@RequiredArgsConstructor
public class CriaturaController {

    private final CriaturaUseCase criaturaUseCase;

    /**
     * Página de inicio.
     *
     * <p>URL: {@code /} (raíz). Así {@code css/creature-nexus.css}
     * → {@code /css/creature-nexus.css} (resuelto por el
     * resource handler estático de Spring Boot).</p>
     *
     * <p>También accesible desde {@code /inicio} por comodidad.</p>
     */
    @GetMapping({"/", "/inicio"})
    public String getIndex(Model model) {
        List<Criatura> criaturasTipos = criaturaUseCase.obtenerTopCriaturasTipos();
        model.addAttribute("criaturasTipos", criaturasTipos);

        return "inicio";
    }

}
