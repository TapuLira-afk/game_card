package com.game.card.domain.model;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Rondas")
@Getter
@Setter
@NoArgsConstructor
public class Rondas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "numero_ronda", nullable = false)
    @Min(value = 1, message = "El número de ronda debe ser al menos 1")
    private int numeroRonda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partida_id", nullable = false)
    @NotNull(message = "La ronda debe pertenecer a una partida")
    private Partida partida;

    @ManyToMany
    @JoinTable(name = "ronda_tablero_local", joinColumns = @JoinColumn(name = "ronda_id"), inverseJoinColumns = @JoinColumn(name = "criatura_id"))
    private Set<Criatura> tableroLocal = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(name = "ronda_tablero_visitante", joinColumns = @JoinColumn(name = "ronda_id"), inverseJoinColumns = @JoinColumn(name = "criatura_id"))
    private Set<Criatura> tableroVisitante = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(name = "ronda_baraja_local", joinColumns = @JoinColumn(name = "ronda_id"), inverseJoinColumns = @JoinColumn(name = "criatura_id"))
    private Set<Criatura> barajaLocal = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(name = "ronda_baraja_visitante", joinColumns = @JoinColumn(name = "ronda_id"), inverseJoinColumns = @JoinColumn(name = "criatura_id"))
    private Set<Criatura> barajaVisitante = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criatura_seleccionada_local_id")
    private Criatura criaturaSeleccionadaLocal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criatura_seleccionada_visitante_id")
    private Criatura criaturaSeleccionadaVisitante;

    @Column(name = "marc_local", nullable = false)
    @Min(value = 0, message = "El marcador local de la ronda no puede ser negativo")
    private int marcLocal;

    @Column(name = "marc_visitante", nullable = false)
    @Min(value = 0, message = "El marcador visitante de la ronda no puede ser negativo")
    private int marcVisitante;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Criatura other))
            return false;

        Long myId = this.getId();
        Long otherId = other.getId();
        if (myId != null && otherId != null) {
            return Objects.equals(myId, otherId);
        }

        return false;
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}