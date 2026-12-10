package com.game.card.domain.value_object;

import com.game.card.domain.model.Ataque;
import com.game.card.domain.model.Criatura;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

@Embeddable
public record Tablero(
                @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "criatura_id", nullable = false) @NotNull(message = "La casilla del tablero debe tener una criatura") Criatura criatura,

                @Enumerated(EnumType.STRING) @Column(name = "estado", nullable = false) @NotNull(message = "El estado de la criatura es obligatorio") EstadoCriatura estado,

                @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "ataque_realizado_id") Ataque ataqueRealizado) {
}