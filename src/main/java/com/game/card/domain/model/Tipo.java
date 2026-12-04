package com.game.card.domain.model;

import java.util.List;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Tipo")
@Getter
@Setter
@NoArgsConstructor
public class Tipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String nombre;

    @Column
    private String urlImg;

    @ManyToMany
    @JoinTable(name = "tipo_debilidades", joinColumns = @JoinColumn(name = "tipo_id"), inverseJoinColumns = @JoinColumn(name = "debilidad_id"))
    private List<Tipo> debilidades;

    @ManyToMany
    @JoinTable(name = "tipo_efectividades", joinColumns = @JoinColumn(name = "tipo_id"), inverseJoinColumns = @JoinColumn(name = "efectividad_id"))
    private List<Tipo> efectividades;
}