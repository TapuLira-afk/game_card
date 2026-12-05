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
    @Column(name = "id")
    private long id;

    @Column(nullable = false, name = "nombre")
    private String nombre;

    @Column(nullable = false, name = "rondas")
    private Long rondas;
}