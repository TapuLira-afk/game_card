package com.game.card.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.game.card.domain.value_object.Resultado;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @Column(name = "alias_local", nullable = false)
    @NotBlank(message = "La partida debe tener un alias para el jugador local")
    @Size(min = 3, max = 50, message = "El alias debe tener entre 3 y 50 caracteres")
    private String aliasLocal;

    @Column(name = "alias_Visitante", nullable = false)
    @NotBlank(message = "La partida debe tener un alias para el jugador visitante")
    @Size(min = 3, max = 50, message = "El alias debe tener entre 3 y 50 caracteres")
    private String aliasVisitante;

    @ManyToOne
    @JoinColumn(name = "mazo_local_id", nullable = false)
    private Mazo local;

    @ManyToOne
    @JoinColumn(name = "mazo_visitante_id", nullable = false)
    private Mazo visitante;

    @OneToMany(mappedBy = "partida", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numeroRonda ASC")
    private List<Rondas> rondas = new ArrayList<>();

    @Column(name = "resultado")
    @Enumerated(EnumType.STRING)
    private Resultado resultado;

    @Column(nullable = false, name = "rondas_empatadas")
    @Min(value = 0, message = "Las rondas empatadas no pueden ser negativas")
    private Long rondasEmpatadas;

    @Column(nullable = false, name = "marc_local")
    @Min(value = 0, message = "El marcador no puede ser negativo")
    private Long marcLocal;

    @Column(nullable = false, name = "marc_visitante")
    @Min(value = 0, message = "El marcador no puede ser negativo")
    private Long marcVisitante;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reglas_id", referencedColumnName = "id")
    private Reglas reglas;

    @Column(nullable = false, updatable = false, name = "fecha")
    private LocalDateTime fecha;

    @PrePersist
    void alCrear() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }
}