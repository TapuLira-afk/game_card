package com.game.card.domain.model;

import java.util.List;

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
    @Column(name = "id")
    private long id;

    @Column(nullable = false, name = "nombre")
    private String nombre;

    @Column(name = "url_img")
    private String urlImg;

    @Column(nullable = false, name = "estilo")
    private String estilo;

    @ManyToMany
    @JoinTable(name = "tipo_debilidades", joinColumns = @JoinColumn(name = "tipo_id"), inverseJoinColumns = @JoinColumn(name = "debilidad_id"))
    private List<Tipo> debilidades;

    @ManyToMany
    @JoinTable(name = "tipo_efectividades", joinColumns = @JoinColumn(name = "tipo_id"), inverseJoinColumns = @JoinColumn(name = "efectividad_id"))
    private List<Tipo> efectividades;
}