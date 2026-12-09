package com.game.card.domain.model;

import com.game.card.domain.value_object.Resultado;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
    @NotNull(message = "La partida necesita un mazo local")
    private Mazo local;

    @ManyToOne
    @JoinColumn(name = "mazo_visitante_id", nullable = false)
    @NotNull(message = "La partida necesita un mazo rival")
    private Mazo visitante;

    @Column(nullable = false, name = "resultado")
    @Enumerated(EnumType.STRING)
    @NotNull(message = "El resultado es obligatorio")
    private Resultado resultado;

    @Column(nullable = false, name = "rondas_empatadas")
    @NotNull(message = "Faltan las rondas empatadas")
    @Min(value = 0, message = "Las rondas empatadas no pueden ser negativas")
    private Long rondasEmpatadas;

    @Column(nullable = false, name = "marc_local")
    @NotNull(message = "Falta el marcador local")
    @Min(value = 0, message = "El marcador no puede ser negativo")
    private Long marcLocal;

    @Column(nullable = false, name = "marc_visitante")
    @NotNull(message = "Falta el marcador visitante")
    @Min(value = 0, message = "El marcador no puede ser negativo")
    private Long marcVisitante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reglas_id", referencedColumnName = "id")
    private Reglas reglas;
}