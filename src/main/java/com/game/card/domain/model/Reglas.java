package com.game.card.domain.model;

import java.util.ArrayList;
import java.util.List;

import com.game.card.domain.value_object.NumeroElemento;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Reglas")
@Getter
@Setter
@NoArgsConstructor
public class Reglas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Column(nullable = false, name = "nombre")
    private String nombre;

    @Column(nullable = false, name = "cartas_distintas")
    private Long cartasDistintas;

    @Column(nullable = false, name = "coste_total")
    private Long costeTotal;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "reglas_elementos", joinColumns = @JoinColumn(name = "reglas_id"))
    private List<NumeroElemento> elementosCriatura = new ArrayList<>();

    @Column(nullable = false, name = "rondas")
    private Long rondas;

    @Column(nullable = false, name = "numero_cartas")
    private Long numCartas;

    @OneToMany(mappedBy = "reglas", fetch = FetchType.EAGER)
    private List<Mazo> mazos = new ArrayList<>();

}