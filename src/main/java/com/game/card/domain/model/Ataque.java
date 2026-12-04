package com.game.card.domain.model;

import com.game.card.domain.value_object.Modo;
import com.game.card.domain.value_object.Stat;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Ataque")
@Getter
@Setter
@NoArgsConstructor
public class Ataque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Modo modo;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "valor", column = @Column(name = "ataque_valor")),
            @AttributeOverride(name = "resquicio", column = @Column(name = "ataque_resquicio"))
    })
    private Stat ataque;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "valor", column = @Column(name = "defensa_valor")),
            @AttributeOverride(name = "resquicio", column = @Column(name = "defensa_resquicio"))
    })
    private Stat defensa;
}