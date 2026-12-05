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

    @Column(nullable = false, name = "nombre")
    private String nombre;

    // Esta es la parte "dueña" de la relación que mapeaste en Criatura
    @ManyToMany
    @JoinTable(name = "mazo_criatura", joinColumns = @JoinColumn(name = "mazo_id"), inverseJoinColumns = @JoinColumn(name = "criatura_id"))
    private List<Criatura> equipo;

    @Column(nullable = false, name = "estamina")
    private Long estamina;
}