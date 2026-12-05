package com.game.card.infraestructure.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.game.card.Application.UseCase.ReglasMazoUseCase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reglas-mazo")
@RequiredArgsConstructor
public class ReglasMazoController {

    private final ReglasMazoUseCase reglasMazoUseCase;
}
