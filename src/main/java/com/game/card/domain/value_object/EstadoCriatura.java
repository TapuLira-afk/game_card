package com.game.card.domain.value_object;

import java.util.concurrent.ThreadLocalRandom;

public enum EstadoCriatura {
    MUERTO,
    VIVO;

    public static EstadoCriatura aleatoria() {
        EstadoCriatura[] valores = values();
        return valores[ThreadLocalRandom.current().nextInt(valores.length)];
    }
}