package com.game.card.infraestructure.Controller;

import java.util.ArrayList;
import java.util.List;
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
import com.game.card.domain.model.Ataque;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Partida;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Tipo;
import com.game.card.domain.value_object.EstadoCriatura;
import com.game.card.domain.value_object.Modo;
import com.game.card.domain.value_object.Posicion;
import com.game.card.domain.value_object.ResumenRonda;
import com.game.card.domain.value_object.Stat;
import com.game.card.domain.value_object.Tablero;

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
            result.rejectValue("reglas.id", "partida.reglas.obligatorio", "Debes elegir un tipo de partida.");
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
        // 1. Tipos elementales
        Tipo fuego = new Tipo();
        fuego.setNombre("Fuego");
        fuego.setEstilo("fuego");

        Tipo planta = new Tipo();
        planta.setNombre("Planta");
        planta.setEstilo("planta");

        Tipo agua = new Tipo();
        agua.setNombre("Agua");
        agua.setEstilo("agua");

        // 2. Ataques
        Ataque ascuas = crearAtaque(1L, "Ascuas", Modo.GOLPE_DIRECTO, 4.0, 1.0, 0.0, 0.0, 4);
        Ataque colmilloIgneo = crearAtaque(2L, "Colmillo ígneo", Modo.GOLPE_DIRECTO, 7.0, 2.0, 1.0, 0.0, 8);
        Ataque llamaradaSolar = crearAtaque(3L, "Llamarada solar", Modo.GOLPE_DIRECTO, 10.0, 3.0, 0.0, 0.0, 25);

        Ataque placaje = crearAtaque(4L, "Placaje", Modo.GOLPE_DIRECTO, 4.0, 0.0, 1.0, 0.0, 3);
        Ataque corteHoja = crearAtaque(5L, "Corte hoja", Modo.GOLPE_DIRECTO, 6.0, 1.0, 2.0, 0.0, 7);
        Ataque mareaAlta = crearAtaque(6L, "Marea alta", Modo.SUBIDA_STAT, 5.0, 1.0, 5.0, 2.0, 10);

        // 3. Criaturas en mano (3 cartas)
        Criatura zorro = crearCriatura(
                101L, "Zorro Solar", fuego, 6, 5, 5L,
                "zorro-solar.png", Posicion.ATAQUE,
                List.of(ascuas, colmilloIgneo, llamaradaSolar));
        Criatura brote = crearCriatura(
                102L, "Brote de Roble", planta, 4, 7, 6L,
                "brote-roble.png", Posicion.DEFENSA,
                List.of(placaje, corteHoja, mareaAlta));
        Criatura triton = crearCriatura(
                103L, "Tritón de Marea", agua, 7, 4, 5L,
                "triton-marea.png", Posicion.ATAQUE,
                List.of(placaje, corteHoja, mareaAlta));

        List<Criatura> manoMock = List.of(zorro, brote, triton);

        // 4. Criaturas en baraja local (para elegir qué cartas sacar)
        Criatura chispita = crearCriatura(
                104L, "Chispita Ígnea", fuego, 5, 3, 4L,
                "chispita-ignea.png", Posicion.ATAQUE,
                List.of(ascuas, placaje));
        Criatura raizGuardiana = crearCriatura(
                105L, "Raíz Guardiana", planta, 3, 8, 7L,
                "raiz-guardiana.png", Posicion.DEFENSA,
                List.of(placaje, corteHoja));
        Criatura gotaAbisal = crearCriatura(
                106L, "Gota Abisal", agua, 6, 5, 5L,
                "gota-abisal.png", Posicion.ATAQUE,
                List.of(placaje, mareaAlta));
        Criatura brasaErrante = crearCriatura(
                107L, "Brasa Errante", fuego, 8, 4, 5L,
                "brasa-errante.png", Posicion.ATAQUE,
                List.of(ascuas, colmilloIgneo));

        List<Criatura> barajaLocalMock = new ArrayList<>(List.of(chispita, raizGuardiana, gotaAbisal, brasaErrante));

        // 5. Tablero de la ronda (local y visitante)
        Criatura fenix = crearCriatura(
                201L, "Fénix Carmesí", fuego, 9, 5, 7L,
                "fenix-carmesi.png", Posicion.ATAQUE, List.of(colmilloIgneo));
        Criatura espinazo = crearCriatura(
                202L, "Espinazo Verde", planta, 6, 4, 6L,
                "espinazo-verde.png", Posicion.DEFENSA, List.of(corteHoja));
        Criatura mareaOscura = crearCriatura(
                203L, "Marea Oscura", agua, 7, 5, 6L,
                "marea-oscura.png", Posicion.ATAQUE, List.of(mareaAlta));

        List<Tablero> tableroLocalMock = List.of(
                new Tablero(fenix, EstadoCriatura.VIVO, colmilloIgneo));
        List<Tablero> tableroVisitanteMock = List.of(
                new Tablero(espinazo, EstadoCriatura.VIVO, corteHoja),
                new Tablero(mareaOscura, EstadoCriatura.VIVO, null));

        // 6. Mazos y partida
        Mazo mazoLocal = new Mazo();
        mazoLocal.setId(1L);
        mazoLocal.setNombre("Viajeros del Alba");
        mazoLocal.setEquipo(new ArrayList<>(manoMock));

        Mazo mazoVisitante = new Mazo();
        mazoVisitante.setId(2L);
        mazoVisitante.setNombre("Furia Elemental");

        Partida partidaMock = new Partida();
        partidaMock.setId(id);
        partidaMock.setAliasLocal("Alex");
        partidaMock.setAliasVisitante("Ordenador");
        partidaMock.setMarcLocal(1L);
        partidaMock.setMarcVisitante(0L);
        partidaMock.setLocal(mazoLocal);
        partidaMock.setVisitante(mazoVisitante);

        // 7. Estado de rondas y última ronda resuelta
        List<String> resultadosMock = List.of("ganada");
        int rondaActualMock = 2;
        int totalRondasMock = 5;

        ResumenRonda ultimaRondaMock = new ResumenRonda();
        ultimaRondaMock.setNumero(1);
        ultimaRondaMock.setResultado("ganada");
        ultimaRondaMock.setCartaLocal(fenix);
        ultimaRondaMock.setCartaVisitante(espinazo);
        ultimaRondaMock.setExplicacion(
                "Fénix Carmesí superó a Espinazo Verde con ventaja elemental de Fuego sobre Planta.");

        // 8. Poblar modelo
        model.addAttribute("partida", partidaMock);
        model.addAttribute("rondaActual", rondaActualMock);
        model.addAttribute("totalRondas", totalRondasMock);
        model.addAttribute("resultadosRondas", resultadosMock);
        model.addAttribute("mano", manoMock);
        model.addAttribute("barajaLocal", barajaLocalMock);
        model.addAttribute("tableroLocal", tableroLocalMock);
        model.addAttribute("tableroVisitante", tableroVisitanteMock);
        model.addAttribute("cartasMazo", barajaLocalMock.size());
        model.addAttribute("cartasDescartadas", 1);
        model.addAttribute("estamina", 20);
        model.addAttribute("posiciones", Posicion.values());
        model.addAttribute("ultimaRonda", ultimaRondaMock);

        return "combate";
    }

    private Criatura crearCriatura(
            long id, String nombre, Tipo tipo, int ataque, int defensa, Long vida,
            String urlImg, Posicion posicion, List<Ataque> ataques) {
        Criatura c = new Criatura();
        c.setId(id);
        c.setNombre(nombre);
        c.setTipo(tipo);
        c.setNivelAtaque(ataque);
        c.setNivelDefensa(defensa);
        c.setVida(vida);
        c.setUrlImg(urlImg);
        c.setPosicion(posicion);
        c.setAtaques(ataques);
        c.setValor((long) ataque + defensa + vida);
        return c;
    }

    private Ataque crearAtaque(
            long id, String nombre, Modo modo,
            double atqValor, double atqResquicio, double defValor, double defResquicio,
            int costeEstamina) {
        Ataque a = new Ataque();
        a.setId(id);
        a.setNombre(nombre);
        a.setModo(modo);
        a.setAtaque(new Stat(atqValor, atqResquicio));
        a.setDefensa(new Stat(defValor, defResquicio));
        a.setCosteEstamina(costeEstamina);
        return a;
    }

    @PostMapping("/combate/{id}/jugar")
    public String postJugar(@PathVariable long id,
            @RequestParam int ronda,
            @RequestParam long cartaId,
            @RequestParam Posicion posicion,
            @RequestParam long ataqueId,
            RedirectAttributes ra) {
        // validar y resolver la ronda
        return "redirect:/combate/" + id;
    }

    // @PostMapping("/combate/{id}/abandonar")
    // public String postAbandonar(@PathVariable long id) { }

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