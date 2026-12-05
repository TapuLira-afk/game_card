package com.game.card.infraestructure.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.game.card.Application.UseCase.PartidaUseCase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/partidas")
@RequiredArgsConstructor
public class PartidaController {

    private final PartidaUseCase partidaUseCase;
}
