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
    @Column(name = "id")
    private long id;

    @ManyToOne
    @JoinColumn(name = "mazo_local_id", nullable = false)
    private Mazo local;

    @ManyToOne
    @JoinColumn(name = "mazo_visitante_id", nullable = false)
    private Mazo visitante;

    @Column(nullable = false, name = "resultado")
    @Enumerated(EnumType.STRING)
    private Resultado resultado;

    @ManyToOne
    @JoinColumn(name = "tipo_partida_id", nullable = false)
    private TipoPartida tipo;

    @Column(nullable = false, name = "rondas")
    private Long rondas;

    @Column(nullable = false, name = "rondas_empatadas")
    private Long rondasEmpatadas;

    @Column(nullable = false, name = "marc_local")
    private Long marcLocal;

    @Column(nullable = false, name = "marc_visitante")
    private Long marcVisitante;
}