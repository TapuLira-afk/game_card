package com.game.card.domain.model;

import java.time.LocalDateTime;

import com.game.card.domain.value_object.Resultado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "historial_partida")
@Getter
@Setter
@NoArgsConstructor
public class HistorialPartida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, length = 50)
    private String alias;

    @Column(nullable = false, length = 50)
    private String aliasBot;

    @Column(name = "nombre_mazo_local", nullable = false, length = 100)
    private String nombreMazoLocal;

    @Column(name = "nombre_mazo_visitante", nullable = false, length = 100)
    private String nombreMazoVisitante;

    @Column(name = "rondas_totales", nullable = false)
    private Long rondasTotales;

    @Column(name = "marc_local", nullable = false)
    private Long marcLocal;

    @Column(name = "marc_visitante", nullable = false)
    private Long marcVisitante;

    @Column(name = "rondas_empatadas", nullable = false)
    private Long rondasEmpatadas;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Resultado resultado; // victoria | derrota | empate
}