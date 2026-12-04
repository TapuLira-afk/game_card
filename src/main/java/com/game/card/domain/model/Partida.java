package com.game.card.domain.model;

import com.game.card.domain.value_object.Resultado;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Partida")
@Getter
@Setter
@NoArgsConstructor
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "mazo_local_id", nullable = false)
    private Mazo local;

    @ManyToOne
    @JoinColumn(name = "mazo_visitante_id", nullable = false)
    private Mazo visitante;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Resultado resultado;

    @ManyToOne
    @JoinColumn(name = "tipo_partida_id", nullable = false)
    private TipoPartida tipo;

    @Column(nullable = false)
    private Long rondas;

    @Column(nullable = false)
    private Long rondasEmpatadas;

    @Column(nullable = false)
    private Long marcLocal;

    @Column(nullable = false)
    private Long marcVisitante;
}