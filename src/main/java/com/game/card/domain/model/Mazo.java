package com.game.card.domain.model;

import java.util.List;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity 
@Table(name = "Mazo")
public class Mazo {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Falta el nombre del mazo.")
    @Column(nullable = false)
    private String nombre;

    @Column()
    private List<Criatura> equipo;

    @Column()
    private int estamina;

    @PrePersist
    public void prePersist() {
        if (Objects.isNull(this.estamina)) {
            this.estamina = 10;
        }
    }
}
