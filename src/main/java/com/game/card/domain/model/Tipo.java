package com.game.card.domain.model;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;

public class Tipo {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Falta el nombre del tipo.")
    @Column(nullable = false)
    private String nombre;

    @Column()
    private String urlImg;

    private List<Tipo> debilidades;

    private List<Tipo> efectividades;

}
