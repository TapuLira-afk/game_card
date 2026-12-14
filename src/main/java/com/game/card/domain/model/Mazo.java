package com.game.card.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "Mazo")
@Getter
@Setter
@NoArgsConstructor
public class Mazo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Column(nullable = false, length = 100, name = "nombre", unique = true)
    @NotBlank(message = "El nombre del mazo es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "mazo_criatura", joinColumns = @JoinColumn(name = "mazo_id"), inverseJoinColumns = @JoinColumn(name = "criatura_id"))
    @NotNull(message = "El mazo debe tener cartas")
    private List<Criatura> equipo = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reglas_id", referencedColumnName = "id")
    private Reglas reglas;

    @Column(updatable = false, name = "fecha")
    private LocalDateTime fecha;

    @PrePersist
    void alCrear() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }
}
