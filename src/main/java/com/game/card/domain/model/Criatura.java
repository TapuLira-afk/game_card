package com.game.card.domain.model;

import java.util.List;

import com.game.card.domain.value_object.Posicion;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Table(name = "Criatura")
@Getter
@Setter
@NoArgsConstructor
public class Criatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "tipo_id")
    private Tipo tipo;

    @Column(nullable = false)
    private int nivelAtaque;

    @Column(nullable = false)
    private int nivelDefensa;

    @Column(nullable = false)
    private Long vida;

    @Column
    private String urlImg;

    @ManyToMany
    @JoinTable(name = "criatura_ataque", joinColumns = @JoinColumn(name = "criatura_id"), inverseJoinColumns = @JoinColumn(name = "ataque_id"))
    private List<Ataque> ataques;

    @Column(nullable = false)
    private Long valor;

    @Column()
    @Enumerated(EnumType.STRING)
    private Posicion posicion;
}