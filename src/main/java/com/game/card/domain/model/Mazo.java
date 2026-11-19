package com.game.card.domain.model;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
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

    @ManyToMany
    @JoinTable(name = "mazo_criatura", 
    joinColumns = @JoinColumn(name = "mazo_id"), 
    inverseJoinColumns = @JoinColumn(name = "criatura_id"))
    private List<Criatura> equipo;

    @Column()
    private int estamina;
}
