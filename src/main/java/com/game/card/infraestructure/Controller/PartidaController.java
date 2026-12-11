package com.game.card.infraestructure.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.validation.Validator;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.Application.UseCase.PartidaUseCase;
import com.game.card.Application.UseCase.ReglasUseCase;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Partida;
import com.game.card.domain.model.Reglas;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class PartidaController {

        private final PartidaUseCase partidaService;
        private final ReglasUseCase reglasService;
        private final MazoUseCase mazoService;
        private final Validator validator;

        @GetMapping("/nueva-partida")
        public String getNuevaPartida(Model model) {
                Partida partida = new Partida();
                List<String> prefijosBots = List.of("mazo-atk", "mazo-def", "mazo-equ");

                List<Mazo> mazosUsuario = mazoService.obtenerTodos().stream()
                                .filter(mb -> prefijosBots.stream()
                                                .noneMatch(prefijo -> mb.getNombre().toLowerCase().startsWith(prefijo)))
                                .toList();

                model.addAttribute("partida", partida);
                model.addAttribute("reglas", obtenerReglas());
                model.addAttribute("mazos", mazosUsuario);

                return "nueva-partida";
        }

        @PostMapping("/nueva-partida")
        public String postNuevaPartida(@ModelAttribute("partida") Partida partida,
                        BindingResult result, Model model) {

                if (partida.getLocal() == null || partida.getReglas() == null) {
                        result.reject("partida.incompleta", "Debes elegir un mazo y unas reglas.");
                        cargarFormulario(model);
                        return "nueva-partida";
                }
                if (partida.getLocal().getId() == 0) {
                        result.rejectValue("local.id", "partida.local.obligatorio", "Debes elegir un mazo.");
                }
                if (partida.getReglas().getId() == 0) {
                        result.rejectValue("reglas.id", "partida.reglas.obligatorio",
                                        "Debes elegir un tipo de partida.");
                }
                if (result.hasErrors()) {
                        cargarFormulario(model);
                        return "nueva-partida";
                }

                Optional<Mazo> mazoReal = mazoService.obtenerPorId(partida.getLocal().getId());
                if (mazoReal.isEmpty()) {
                        result.rejectValue("local.id", "partida.local.inexistente", "El mazo elegido no existe.");
                        cargarFormulario(model);
                        return "nueva-partida";
                }
                if (!Objects.equals(partida.getReglas().getId(), mazoReal.get().getReglas().getId())) {
                        result.rejectValue("reglas.id", "partida.reglas.incompatible",
                                        "Ese mazo no está construido para las reglas elegidas.");
                        cargarFormulario(model);
                        return "nueva-partida";
                }

                Optional<Mazo> mazoBot = mazoService.elegirMazoBotIdoneo(mazoReal.get());
                if (mazoBot.isEmpty()) {
                        result.reject("partida.bot.inexistente", "No hay mazo del ordenador para esas reglas.");
                        cargarFormulario(model);
                        return "nueva-partida";
                }

                partida.setLocal(mazoReal.get());
                partida.setReglas(mazoReal.get().getReglas());
                partida.setVisitante(mazoBot.get());
                partida.setAliasVisitante(mazoBot.get().getNombre());
                partida.setMarcLocal(0L);
                partida.setMarcVisitante(0L);
                partida.setRondasEmpatadas(0L);

                validator.validate(partida, result);
                if (result.hasErrors()) {
                        cargarFormulario(model);
                        return "nueva-partida";
                }

                Partida guardada = partidaService.crear(partida);
                return "redirect:/combate/" + guardada.getId();
        }

        @GetMapping("/historial")
        public String getMethod() {
                return "historial";
        }

        @GetMapping("/combate/{id}")
        public String getCombate(@PathVariable Long id) {

                return "combate";
        }

        @GetMapping("/resultado")
        public String getResultado() {
                return "resultado";
        }

        private List<Reglas> obtenerReglas() {
                return List.of(
                                reglasService.crearReglasPartidaCorta(),
                                reglasService.crearReglasPartidaMedia(),
                                reglasService.crearReglasPartidaLarga());
        }

        private void cargarFormulario(Model model) {
                List<String> prefijosBots = List.of("mazo-atk", "mazo-def", "mazo-equ");
                List<Mazo> mazosUsuario = mazoService.obtenerTodos().stream()
                                .filter(mb -> prefijosBots.stream()
                                                .noneMatch(p -> mb.getNombre().toLowerCase().startsWith(p)))
                                .toList();

                model.addAttribute("reglas", obtenerReglas());
                model.addAttribute("mazos", mazosUsuario);
        }

}