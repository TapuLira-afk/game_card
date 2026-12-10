package com.game.card.infraestructure.Controller;

import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.Application.UseCase.ReglasUseCase;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Reglas;

import org.springframework.ui.Model;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class MazoController {

    private final MazoUseCase mazoService;
    private final ReglasUseCase reglasService;
    private final CriaturaUseCase criaturaService;

    @GetMapping("/mazos")
    public String getMazo(@RequestParam(defaultValue = "corta") String tipoRegla, Model model) {
        Reglas reglas = switch (tipoRegla.toLowerCase()) {
            case "media" -> reglasService.crearReglasPartidaMedia();
            case "larga" -> reglasService.crearReglasPartidaLarga();
            default -> reglasService.crearReglasPartidaCorta();
        };

        List<Mazo> todosLosMazosDeLaRegla = mazoService.obtenerMazosPorRegla(reglas);

        if (todosLosMazosDeLaRegla.isEmpty()) {
            mazoService.construirMazoAtk(reglas);
            mazoService.construirMazoDef(reglas);
            mazoService.construirMazoEqu(reglas);

            todosLosMazosDeLaRegla = mazoService.obtenerMazosPorRegla(reglas);
        }

        List<String> prefijosBots = List.of("mazo-atk", "mazo-def", "mazo-equ");

        List<Mazo> mazosBot = todosLosMazosDeLaRegla.stream()
                .filter(mb -> prefijosBots.stream()
                        .anyMatch(prefijo -> mb.getNombre().toLowerCase().startsWith(prefijo)))
                .toList();

        List<Mazo> mazosUsuario = todosLosMazosDeLaRegla.stream()
                .filter(mb -> prefijosBots.stream()
                        .noneMatch(prefijo -> mb.getNombre().toLowerCase().startsWith(prefijo)))
                .toList();

        model.addAttribute("reglas", reglas);
        model.addAttribute("mazosBot", mazosBot);
        model.addAttribute("mazos", mazosUsuario);

        return "mazos";
    }

    @GetMapping("/mazo/nueva")
    public String getFormularioMazo(Model model) {
        List<Reglas> reglas = List.of(
                reglasService.crearReglasPartidaCorta(),
                reglasService.crearReglasPartidaMedia(),
                reglasService.crearReglasPartidaLarga());
        List<Criatura> criaturas = criaturaService.obtenerTodos();

        model.addAttribute("reglas", reglas);
        model.addAttribute("criaturas", criaturas);
        model.addAttribute("mazo", new Mazo());

        return "formulario-mazo";
    }
}