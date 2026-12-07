package com.game.card.infraestructure.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.game.card.Application.UseCase.MazoUseCase;

import org.springframework.ui.Model;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class MazoController {

    private final MazoUseCase mazoService;

    @GetMapping("/mazos")
    public String getMazo(Model model) {

        return "mazos";
    }


    @GetMapping("/mazo/nueva")
    public String getFormularioMazo() {
        return "formulario-mazo";
    }

}