package com.game.card.domain.value_object;

import com.game.card.domain.model.Tipo;

public record costeTipo(
        Tipo tipo,
        Long costeTotal,
        int minimo) {

}
