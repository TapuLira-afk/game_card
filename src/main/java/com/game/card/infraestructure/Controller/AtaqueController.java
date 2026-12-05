package com.game.card.infraestructure.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.game.card.Application.UseCase.AtaqueUseCase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ataques")
@RequiredArgsConstructor
public class AtaqueController {

    private final AtaqueUseCase ataqueUseCase;
}
