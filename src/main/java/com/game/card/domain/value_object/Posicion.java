package com.game.card.domain.value_object;

import java.util.concurrent.ThreadLocalRandom;

public enum Posicion {
    ATAQUE, DEFENSA;

    public static Posicion aleatoria() {
        Posicion[] valores = values();
        return valores[ThreadLocalRandom.current().nextInt(valores.length)];
    }
}
