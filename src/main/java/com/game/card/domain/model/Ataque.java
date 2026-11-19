package com.game.card.domain.model;

import jakarta.persistence.ManyToMany;

public class Ataque {

    @ManyToMany(mappedBy = "criatura")
    private Criatura criatura;
}
