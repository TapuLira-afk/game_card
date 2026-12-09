package com.game.card.domain.value_object;

import com.game.card.domain.model.Tipo;

public record CosteTipo(
                Tipo tipo,
                Long costeTotal,
                int minimo) {
}
