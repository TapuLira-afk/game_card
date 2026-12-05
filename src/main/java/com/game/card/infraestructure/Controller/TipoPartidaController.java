package com.game.card.infraestructure.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.game.card.Application.UseCase.TipoPartidaUseCase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tipo-partidas")
@RequiredArgsConstructor
public class TipoPartidaController {

    private final TipoPartidaUseCase tipoPartidaUseCase;
}
