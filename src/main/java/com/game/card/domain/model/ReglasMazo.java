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
    @Column(name = "id")
    private long id;

    @Column(nullable = false, name = "nombre")
    private String nombre;

    @Column(nullable = false, name = "cartas_distintas")
    private Long cartasDistintas;

    @Column(nullable = false, name = "coste_total")
    private Long costeTotal;

    @Column(nullable = false, name = "element_critura")
    private Long elementCritura;

    @Column(nullable = false, name = "estamina")
    private Long estamina;
}