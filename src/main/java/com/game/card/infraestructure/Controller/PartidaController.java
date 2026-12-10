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
import com.game.card.domain.model.Rondas;
import com.game.card.domain.value_object.Posicion;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class PartidaController {

        private static final List<String> PREFIJOS_BOTS = List.of("mazo-atk", "mazo-def", "mazo-equ");

        private final PartidaUseCase partidaService;
        private final ReglasUseCase reglasService;
        private final MazoUseCase mazoService;
        private final Validator validator;

        // ── NUEVA PARTIDA ─────────────────────────────────────────────

        @GetMapping("/nueva-partida")
        public String getNuevaPartida(Model model) {
                model.addAttribute("partida", new Partida());
                cargarFormulario(model);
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

                Mazo mazoReal = mazoService.obtenerPorId(partida.getLocal().getId()).orElse(null);
                if (mazoReal == null) {
                        result.rejectValue("local.id", "partida.local.inexistente", "El mazo elegido no existe.");
                        cargarFormulario(model);
                        return "nueva-partida";
                }
                if (!Objects.equals(partida.getReglas().getId(), mazoReal.getReglas().getId())) {
                        result.rejectValue("reglas.id", "partida.reglas.incompatible",
                                        "Ese mazo no está construido para las reglas elegidas.");
                        cargarFormulario(model);
                        return "nueva-partida";
                }

                Mazo mazoBot = mazoService.elegirMazoBotIdoneo(mazoReal).orElse(null);
                if (mazoBot == null) {
                        result.reject("partida.bot.inexistente", "No hay mazo del ordenador para esas reglas.");
                        cargarFormulario(model);
                        return "nueva-partida";
                }

                partida.setLocal(mazoReal);
                partida.setReglas(mazoReal.getReglas());
                partida.setVisitante(mazoBot);
                partida.setAliasVisitante(mazoBot.getNombre());
                partida.setMarcLocal(0L);
                partida.setMarcVisitante(0L);
                partida.setRondasEmpatadas(0L);

                validator.validate(partida, result);
                if (result.hasErrors()) {
                        cargarFormulario(model);
                        return "nueva-partida";
                }

                // ⬇ El servicio crea la partida Y la primera ronda con la baraja del mazo.
                Partida guardada = partidaService.crearConPrimeraRonda(partida);
                return "redirect:/combate/" + guardada.getId();
        }

        // ── COMBATE ──────────────────────────────────────────────────

        @GetMapping("/combate/{id}")
        public String getCombate(@PathVariable Long id, Model model, RedirectAttributes ra) {
                Partida partida = partidaService.obtenerPorId(id).orElse(null);
                if (partida == null) {
                        ra.addFlashAttribute("mensajeError", "No existe la partida " + id);
                        return "redirect:/nueva-partida";
                }
                if (partida.getResultado() != null) {
                        return "redirect:/resultado/" + id;
                }

                List<Rondas> rondas = partida.getRondas();
                int totalRondas = partida.getReglas().getRondas().intValue();
                int rondaActual = rondas.isEmpty() ? 1 : Math.min(rondas.size(), totalRondas);

                List<String> resultadosRondas = rondas.stream()
                                .limit(Math.max(0, rondaActual - 1))
                                .map(this::resultadoRonda)
                                .toList();

                Rondas rondaEnCurso = rondas.isEmpty() ? null : rondas.get(rondas.size() - 1);
                Rondas ultimaRonda = rondas.size() >= 2 ? rondas.get(rondas.size() - 2) : null;

                model.addAttribute("partida", partida);
                model.addAttribute("rondaActual", rondaActual);
                model.addAttribute("totalRondas", totalRondas);
                model.addAttribute("resultadosRondas", resultadosRondas);
                model.addAttribute("posiciones", Posicion.values());
                model.addAttribute("tableroLocal", rondaEnCurso != null ? rondaEnCurso.getTableroLocal() : List.of());
                model.addAttribute("tableroVisitante",
                                rondaEnCurso != null ? rondaEnCurso.getTableroVisitante() : List.of());
                model.addAttribute("barajaLocal", rondaEnCurso != null ? rondaEnCurso.getBarajaLocal() : List.of());
                model.addAttribute("estamina", partida.getReglas().getEstamina());
                model.addAttribute("ultimaRonda", ultimaRonda);
                return "combate";
        }

        @PostMapping("/combate/{id}/sacar-cartas")
        public String sacarCartas(@PathVariable Long id,
                        @RequestParam(required = false) List<Long> cartasIds,
                        RedirectAttributes ra) {
                if (cartasIds == null || cartasIds.isEmpty() || cartasIds.size() != 3) {
                        ra.addFlashAttribute("mensajeError", "Selecciona tres cartas de tu baraja.");
                        return "redirect:/combate/" + id;
                }

                try {
                        partidaService.sacarCartas(id, cartasIds);
                        ra.addFlashAttribute("mensajeExito", "Cartas sacadas al tablero.");
                } catch (IllegalStateException | IllegalArgumentException e) {
                        ra.addFlashAttribute("mensajeError", e.getMessage());
                }
                return "redirect:/combate/" + id;
        }

        @PostMapping("/combate/{id}/jugar-ronda")
        public String postJugarRonda(@PathVariable Long id,
                        @RequestParam Map<String, String> allParams,
                        RedirectAttributes ra) {
                try {
                        partidaService.jugarRonda(id, allParams);
                        ra.addFlashAttribute("mensajeExito", "Ronda resuelta.");
                } catch (IllegalStateException | IllegalArgumentException e) {
                        ra.addFlashAttribute("mensajeError", e.getMessage());
                }
                return "redirect:/combate/" + id;
        }

        // ── RESULTADO ────────────────────────────────────────────────

        @GetMapping("/resultado/{id}")
        public String getResultado(@PathVariable Long id, Model model, RedirectAttributes ra) {
                Partida partida = partidaService.obtenerPorId(id).orElse(null);
                if (partida == null) {
                        ra.addFlashAttribute("mensajeError", "No existe la partida " + id);
                        return "redirect:/nueva-partida";
                }
                model.addAttribute("partida", partida);
                return "resultado";
        }

        // ── HISTORIAL ────────────────────────────────────────────────

        @GetMapping("/historial")
        public String getHistorial() {
                return "historial";
        }

        // ── HELPERS ──────────────────────────────────────────────────

        private String resultadoRonda(Rondas r) {
                if (r.getMarcLocal() > r.getMarcVisitante())
                        return "ganada";
                if (r.getMarcLocal() < r.getMarcVisitante())
                        return "perdida";
                return "empate";
        }

        private List<Reglas> obtenerReglas() {
                return List.of(
                                reglasService.crearReglasPartidaCorta(),
                                reglasService.crearReglasPartidaMedia(),
                                reglasService.crearReglasPartidaLarga());
        }

        private void cargarFormulario(Model model) {
                List<Mazo> mazosUsuario = mazoService.obtenerTodos().stream()
                                .filter(mb -> PREFIJOS_BOTS.stream()
                                                .noneMatch(p -> mb.getNombre().toLowerCase().startsWith(p)))
                                .toList();
                model.addAttribute("reglas", obtenerReglas());
                model.addAttribute("mazos", mazosUsuario);
        }
}