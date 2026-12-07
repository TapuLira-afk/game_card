package com.game.card.domain.value_object;

import com.game.card.domain.model.Tipo;

import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Embeddable
public record NumeroElemento(
                @ManyToOne @JoinColumn(name = "tipo_id") Tipo tipo,
                int numero) {
}