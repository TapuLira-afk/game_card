package com.game.card.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "TipoPartida")
@Getter
@Setter
@NoArgsConstructor
public class TipoPartida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private Long rondas;
}