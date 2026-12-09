package com.game.card.domain.model;

import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
    private Long id;

    @Column(nullable = false, unique = true, length = 50, name = "nombre")
    @NotBlank(message = "El nombre del elemento es obligatorio")
    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    private String nombre;

    @Column(name = "url_img")
    @Size(max = 255, message = "La ruta de la imagen es demasiado larga")
    private String urlImg;

    @Column(nullable = false, name = "estilo")
    @NotBlank(message = "El estilo es obligatorio")
    private String estilo;

    @ManyToMany
    @JoinTable(name = "tipo_debilidades", joinColumns = @JoinColumn(name = "tipo_id"), inverseJoinColumns = @JoinColumn(name = "debilidad_id"))
    private List<Tipo> debilidades;

    @ManyToMany
    @JoinTable(name = "tipo_efectividades", joinColumns = @JoinColumn(name = "tipo_id"), inverseJoinColumns = @JoinColumn(name = "efectividad_id"))
    private List<Tipo> efectividades;
}