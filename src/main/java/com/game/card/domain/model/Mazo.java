package com.game.card.domain.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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

    @OneToMany(mappedBy = "mazo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Criatura> equipo = new ArrayList<>();

    @Column(nullable = false, name = "estamina")
    private Long estamina;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reglas_id", referencedColumnName = "id")
    private Reglas reglas;

}