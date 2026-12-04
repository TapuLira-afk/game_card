package com.game.card.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ReglasMazo")
@Getter
@Setter
@NoArgsConstructor
public class ReglasMazo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private Long cartasDistintas;

    @Column(nullable = false)
    private Long costeTotal;

    @Column(nullable = false)
    private Long elementCritura;

    @Column(nullable = false)
    private Long estamina;
}