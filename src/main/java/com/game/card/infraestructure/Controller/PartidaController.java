package com.game.card.infraestructure.Controller;

import com.game.card.Application.Service.RondasService;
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
import com.game.card.Application.UseCase.RondasUseCase;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Partida;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Rondas;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@RequiredArgsConstructor
public class PartidaController {

        private final RondasUseCase rondasService;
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

                mazoService.ramdomizarMazo(mazoBot.get());
                mazoService.ramdomizarMazo(mazoReal.get());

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
        public String getCombate(@PathVariable Long id, BindingResult result, Model model) {
                Rondas rondaAnterior = new Rondas();
                Optional<Partida> partida = partidaService.obtenerPorId(id);
                if (partida.isEmpty()) {
                        result.reject("partida", "Partida no encontrada.");
                        return "redirect:nueva-partida";
                }

                Reglas reglas = partida.get().getReglas().getNombre().isBlank()
                                ? reglasService.obtenerPorId(partida.get().getReglas().getId()).get()
                                : partida.get().getReglas();
                if (Objects.isNull(reglas)) {
                        result.reject("partida", "Partida no encontrada.");
                        return "redirect:nueva-partida";
                }
                int numRondas = partida.get().getRondas().size();
                Rondas ronda = rondasService.montarRonda(partida.get().getVisitante(),
                                partida.get().getLocal(), reglas, numRondas);

                try {
                        rondaAnterior = partida.get().getRondas().get(numRondas - 1);
                } catch (ArrayIndexOutOfBoundsException e) {
                        rondaAnterior = null;
                }

                partida.get().getRondas().add(ronda);
                Map<Long, String> progresoPartida = partidaService.progresoPartida(partida.get());

                model.addAttribute("partida", partida.get());
                model.addAttribute("reglas", reglas);
                model.addAttribute("ronda", ronda);
                model.addAttribute("progresoPartida", progresoPartida);
                model.addAttribute("rondaAnterior", rondaAnterior);
                model.addAttribute("numRonda", numRondas);
                model.addAttribute("numDescarta", ronda.getBarajaLocal().size() - ronda.getTableroLocal().size());
                model.addAttribute("numTablero", ronda.getTableroLocal().size());
                model.addAttribute("numBaraja", ronda.getBarajaLocal().size());

                return "combate";
        }

        @PostMapping("/combate/{id}")
        public String postCombate(@PathVariable Long id, @Valid @ModelAttribute("partida") Partida partida,
                        BindingResult result, Model model) {

                if (Objects.isNull(partida) || result.hasErrors()) {
                        result.reject("partida", "Partida no encontrada.");
                        return "redirect:/combate/" + id;
                }

                return "redirect:/combate/" + id;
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