package com.game.card.domain.value_object;

import com.game.card.domain.model.Criatura;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResumenRonda {
    private int numero;
    private String resultado;
    private Criatura cartaLocal;
    private Criatura cartaVisitante;
    private String explicacion;
}
