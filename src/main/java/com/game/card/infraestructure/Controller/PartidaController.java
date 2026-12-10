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
import com.game.card.Application.UseCase.RondasUseCase;
import com.game.card.domain.model.Ataque;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Partida;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Rondas;
import com.game.card.domain.value_object.EstadoCriatura;
import com.game.card.domain.value_object.Posicion;
import com.game.card.domain.value_object.Tablero;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class PartidaController {

        private final PartidaUseCase partidaService;
        private final RondasUseCase rondasService;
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
        public String getCombate(@PathVariable long id, Model model) {
                Partida partida = partidaService.obtenerPorId(id).orElseThrow();
                List<Rondas> rondas = partida.getRondas();
                int rondaActual = rondas.isEmpty() ? 1 : rondas.size();

                List<String> resultadosRondas = rondas.stream()
                                .limit(Math.max(0, rondaActual - 1))
                                .map(r -> r.getMarcLocal() > r.getMarcVisitante() ? "ganada"
                                                : (r.getMarcLocal() < r.getMarcVisitante() ? "perdida" : "empate"))
                                .toList();

                Rondas rondaEnCurso = rondas.isEmpty() ? null : rondas.get(rondaActual - 1);
                Rondas ultimaRonda = rondas.size() >= 2 ? rondas.get(rondas.size() - 2) : null;

                model.addAttribute("partida", partida);
                model.addAttribute("rondaActual", rondaActual);
                model.addAttribute("totalRondas", partida.getReglas().getRondas());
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

        @PostMapping("/{id}/sacar-cartas")
        public String sacarCartas(
                        @PathVariable Long id,
                        @RequestParam(required = false) List<Long> cartasIds,
                        RedirectAttributes redirectAttributes) {

                Partida partida = partidaService.obtenerPorId(id).orElseThrow();
                List<Rondas> rondas = partida.getRondas();

                if (rondas == null || rondas.isEmpty()) {
                        redirectAttributes.addFlashAttribute("mensajeError",
                                        "No hay una ronda activa en esta partida.");
                        return "redirect:/combate/" + id;
                }

                if (cartasIds == null || cartasIds.isEmpty()) {
                        redirectAttributes.addFlashAttribute("mensajeError",
                                        "Selecciona al menos una carta de tu baraja.");
                        return "redirect:/combate/" + id;
                }

                Rondas rondaActual = rondas.get(rondas.size() - 1);
                List<Criatura> barajaLocal = rondaActual.getBarajaLocal();
                List<Tablero> tableroLocal = rondaActual.getTableroLocal();

                List<Criatura> seleccionadas = barajaLocal.stream()
                                .filter(c -> cartasIds.contains(c.getId()))
                                .toList();

                if (seleccionadas.isEmpty()) {
                        redirectAttributes.addFlashAttribute("mensajeError",
                                        "Las cartas seleccionadas no están en tu baraja.");
                        return "redirect:/combate/" + id;
                }

                for (Criatura carta : seleccionadas) {
                        barajaLocal.remove(carta);
                        if (carta.getPosicion() == null) {
                                carta.setPosicion(Posicion.ATAQUE);
                        }
                        tableroLocal.add(new Tablero(carta, EstadoCriatura.VIVO, null));
                }

                partidaService.crear(partida);
                redirectAttributes.addFlashAttribute("mensajeExito", "Cartas sacadas al tablero.");
                return "redirect:/combate/" + id;
        }

        @PostMapping("/{id}/jugar-ronda")
        public String postJugarRonda(
                        @PathVariable Long id,
                        @RequestParam(required = false) List<Long> cartaIds,
                        @RequestParam Map<String, String> allParams,
                        RedirectAttributes redirectAttributes) {

                Partida partida = partidaService.obtenerPorId(id).orElseThrow();
                List<Rondas> rondas = partida.getRondas();

                if (rondas == null || rondas.isEmpty()) {
                        redirectAttributes.addFlashAttribute("mensajeError", "No hay una ronda activa para jugar.");
                        return "redirect:/combate/" + id;
                }

                Rondas rondaEnCurso = rondas.get(rondas.size() - 1);
                List<Tablero> tableroLocal = rondaEnCurso.getTableroLocal();

                // Aplicar posición y ataque elegidos en el formulario a cada casilla local
                for (int i = 0; i < tableroLocal.size(); i++) {
                        Tablero casilla = tableroLocal.get(i);
                        Criatura criatura = casilla.criatura();
                        if (criatura == null) {
                                continue;
                        }

                        String posParam = allParams.get("posicion_" + criatura.getId());
                        Posicion posicionElegida = (posParam != null && !posParam.isBlank())
                                        ? Posicion.valueOf(posParam)
                                        : (criatura.getPosicion() != null ? criatura.getPosicion() : Posicion.ATAQUE);
                        criatura.setPosicion(posicionElegida);

                        String atqParam = allParams.get("ataqueId_" + criatura.getId());
                        Ataque ataqueElegido = null;
                        if (atqParam != null && !atqParam.isBlank() && criatura.getAtaques() != null) {
                                Long ataqueId = Long.valueOf(atqParam);
                                ataqueElegido = criatura.getAtaques().stream()
                                                .filter(a -> a.getId() == ataqueId)
                                                .findFirst()
                                                .orElse(null);
                        }

                        tableroLocal.set(i, new Tablero(criatura, casilla.estado(), ataqueElegido));
                }

                int estamina = partida.getReglas().getEstamina().intValue();
                Rondas siguienteRonda = rondasService.jugarRonda(rondaEnCurso, estamina);
                siguienteRonda.setPartida(partida);
                rondas.add(siguienteRonda);

                partidaService.crear(partida);
                redirectAttributes.addFlashAttribute("mensajeExito",
                                "Ronda " + rondaEnCurso.getNumeroRonda() + " resuelta.");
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