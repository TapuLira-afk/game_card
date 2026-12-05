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
        @Column(name = "id")
        private long id;

        @Column(nullable = false, name = "nombre")
        private String nombre;

        @Column(nullable = false, name = "modo")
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

        @Column(nullable = false, name = "coste_estamina")
        private int costeEstamina;
}