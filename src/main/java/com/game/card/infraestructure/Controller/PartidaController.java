package com.game.card.infraestructure.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.validation.Validator;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

import com.game.card.Application.UseCase.HistorialUseCase;
import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.Application.UseCase.PartidaUseCase;
import com.game.card.Application.UseCase.ReglasUseCase;
import com.game.card.Application.UseCase.RondasUseCase;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.HistorialPartida;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Partida;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Rondas;
import com.game.card.domain.value_object.Posicion;
import com.game.card.infraestructure.dto.logBatallaDto;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class PartidaController {

        private final RondasUseCase rondasService;
        private final PartidaUseCase partidaService;
        private final ReglasUseCase reglasService;
        private final MazoUseCase mazoService;
        private final HistorialUseCase historialService;
        private final Validator validator;

        // ==================== GET ====================

        @GetMapping("/nueva-partida")
        public String getNuevaPartida(Model model) {
                Partida partida = new Partida();
                List<String> prefijosBots = List.of("mazo-atk", "mazo-def", "mazo-equ");

                List<Mazo> mazosUsuario = mazoService.obtenerTodos().stream()
                                .filter(mb -> prefijosBots.stream()
                                                .noneMatch(prefijo -> mb.getNombre().toLowerCase().startsWith(prefijo)))
                                .toList();

                List<Mazo> mazosBot = mazoService.obtenerTodos().stream()
                                .filter(mb -> prefijosBots.stream()
                                                .anyMatch(prefijo -> mb.getNombre().toLowerCase().startsWith(prefijo)))
                                .toList();

                if (mazosBot.isEmpty()) {
                        obtenerReglas().forEach(r -> {
                                mazoService.construirMazoAtk(r);
                                mazoService.construirMazoDef(r);
                                mazoService.construirMazoEqu(r);
                        });
                }

                model.addAttribute("partida", partida);
                model.addAttribute("reglas", obtenerReglas());
                model.addAttribute("mazos", mazosUsuario);

                return "nueva-partida";
        }

        @GetMapping("/historial")
        public String getHistorial(@RequestParam(required = false) Long tipo, Model model) {
                Long filtro = (tipo != null && List.of(3L, 5L, 10L).contains(tipo)) ? tipo : null;
                model.addAttribute("partidas", historialService.obtenerTodas(filtro));
                model.addAttribute("tipo", filtro);
                return "historial";
        }

        @GetMapping("/combate/{id}")
        public String getCombate(@PathVariable Long id, Model model, RedirectAttributes redirectAttrs) {

                Optional<Partida> optPartida = partidaService.obtenerPorId(id);
                if (optPartida.isEmpty()) {
                        redirectAttrs.addFlashAttribute("error", "Partida no encontrada.");
                        return "redirect:/nueva-partida";
                }
                Partida partida = optPartida.get();

                Reglas reglas = partida.getReglas();
                if (reglas == null) {
                        redirectAttrs.addFlashAttribute("error", "La partida no tiene reglas asociadas.");
                        return "redirect:/nueva-partida";
                }

                List<Rondas> todas = partida.getRondas() == null ? new ArrayList<>() : partida.getRondas();

                List<Rondas> jugadas = todas.stream()
                                .filter(r -> r.getCriaturaSeleccionadaLocal() != null
                                                && r.getCriaturaSeleccionadaVisitante() != null)
                                .toList();

                if (jugadas.size() >= reglas.getRondas()) {
                        HistorialPartida h = historialService.finalizar(id);
                        return "redirect:/resultado/" + h.getId();
                }

                Rondas rondaAnterior = jugadas.isEmpty() ? null : jugadas.get(jugadas.size() - 1);

                Rondas ronda = todas.stream()
                                .filter(r -> r.getCriaturaSeleccionadaLocal() == null)
                                .findFirst()
                                .orElse(null);

                if (ronda == null) {
                        Set<Long> usadasLocal = jugadas.stream()
                                        .map(r -> r.getCriaturaSeleccionadaLocal().getId())
                                        .collect(Collectors.toSet());
                        Set<Long> usadasVisitante = jugadas.stream()
                                        .map(r -> r.getCriaturaSeleccionadaVisitante().getId())
                                        .collect(Collectors.toSet());

                        ronda = rondasService.montarRonda(
                                        partida.getVisitante(), partida.getLocal(), reglas, jugadas.size() + 1,
                                        usadasLocal, usadasVisitante);
                        ronda.setPartida(partida);
                        ronda = rondasService.crear(ronda);
                }

                model.addAttribute("partida", partida);
                model.addAttribute("reglas", reglas);
                model.addAttribute("ronda", ronda);
                model.addAttribute("progresoPartida", partidaService.progresoPartida(partida));
                model.addAttribute("rondaAnterior", rondaAnterior);
                model.addAttribute("numRonda", ronda.getNumeroRonda());
                model.addAttribute("numDescarta", jugadas.size());
                model.addAttribute("numTablero", ronda.getTableroLocal().size());
                model.addAttribute("numBaraja", ronda.getBarajaLocal().size());
                model.addAttribute("posicion", Posicion.values());

                return "combate";
        }

        @GetMapping("/resultado/{id}")
        public String getResultado(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttrs) {
                HistorialPartida h = historialService.obtenerPorId(id).orElse(null);
                if (h == null) {
                        redirectAttrs.addFlashAttribute("error", "Resultado no encontrado.");
                        return "redirect:/historial";
                }
                model.addAttribute("h", h);
                return "resultado";
        }

        @GetMapping("/documentacion")
        public String getDocumentacion() {
                return "documentacion";
        }

        // ==================== POST ====================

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

        @PostMapping("/combate/{id}")
        public String postCombate(@PathVariable("id") Long id,
                        @RequestParam(required = false) Long idRonda,
                        @RequestParam(required = false) Long idCriatura,
                        @RequestParam() String posicion,
                        Model model,
                        RedirectAttributes redirectAttrs) {

                if (idRonda == null || idCriatura == null) {
                        redirectAttrs.addFlashAttribute("error", "Faltan datos del combate.");
                        return "redirect:/combate/" + id;
                }

                Partida partida = partidaService.obtenerPorId(id).orElse(null);
                if (partida == null) {
                        redirectAttrs.addFlashAttribute("error", "Partida no encontrada.");
                        return "redirect:/nueva-partida";
                }

                Rondas ronda = partida.getRondas().stream()
                                .filter(r -> Objects.equals(r.getId(), idRonda))
                                .findFirst()
                                .orElse(null);
                if (ronda == null) {
                        redirectAttrs.addFlashAttribute("error", "Ronda no encontrada.");
                        return "redirect:/combate/" + id;
                }

                if (ronda.getCriaturaSeleccionadaLocal() != null
                                && ronda.getCriaturaSeleccionadaVisitante() != null) {
                        redirectAttrs.addFlashAttribute("error", "La ronda ya está jugada.");
                        return "redirect:/combate/" + id;
                }

                Criatura criatura = ronda.getTableroLocal().stream()
                                .filter(c -> Objects.equals(c.getId(), idCriatura))
                                .findFirst()
                                .orElse(null);
                if (criatura == null) {
                        redirectAttrs.addFlashAttribute("error", "Criatura no encontrada.");
                        return "redirect:/combate/" + id;
                }
                if (posicion == null || posicion.isBlank()) {
                        throw new IllegalArgumentException("La posición es obligatoria");
                }
                criatura.setPosicion(Posicion.valueOf(posicion.trim().toUpperCase()));
                ronda.setCriaturaSeleccionadaLocal(criatura);
                rondasService.seleccionarCriaturaBot(ronda);
                List<logBatallaDto> logBatalla = rondasService.simularRonda(ronda);
                rondasService.actualizar(ronda);

                if (ronda.getMarcLocal() > ronda.getMarcVisitante()) {
                        partida.setMarcLocal(partida.getMarcLocal() + 1);
                } else if (ronda.getMarcVisitante() > ronda.getMarcLocal()) {
                        partida.setMarcVisitante(partida.getMarcVisitante() + 1);
                } else {
                        partida.setRondasEmpatadas(partida.getRondasEmpatadas() + 1);
                }

                partidaService.actualizar(partida);

                if (ronda.getNumeroRonda() >= partida.getReglas().getRondas().intValue()) {
                        HistorialPartida h = historialService.finalizar(id);
                        return "redirect:/resultado/" + h.getId();
                }

                redirectAttrs.addFlashAttribute("log", logBatalla);
                return "redirect:/combate/" + id;
        }

        @PostMapping("/combate/{id}/abandonar")
        public String postAbandonar(@PathVariable("id") Long id, RedirectAttributes redirectAttrs) {
                Partida partida = partidaService.obtenerPorId(id).orElse(null);
                if (partida == null) {
                        redirectAttrs.addFlashAttribute("error", "Partida no encontrada.");
                        return "redirect:/nueva-partida";
                }
                try {
                        partidaService.abandonarPartida(partida);
                        partidaService.actualizar(partida);
                } catch (Exception e) {
                        redirectAttrs.addFlashAttribute("error", "No se puede abandonar la partida.");
                        return "redirect:/combate/" + id;
                }
                return "redirect:/combate/" + id + "/resultado";
        }

        // ==================== HELPERS ====================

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

                model.addAttribute("reglas", reglasService == null ? List.of() : obtenerReglas());
                model.addAttribute("mazos", mazosUsuario);
        }

}