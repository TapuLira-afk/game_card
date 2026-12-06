package com.game.card.infraestructure.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.game.card.Application.UseCase.PartidaUseCase;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PartidaController {

    private final PartidaUseCase partidaUseCase;

    @GetMapping("/nueva-partida")
    public String getMethodName() {
        return "nueva-partida";
    }

    @GetMapping("/historial")
    public String getMethod() {
        return "historial";
    }
}
