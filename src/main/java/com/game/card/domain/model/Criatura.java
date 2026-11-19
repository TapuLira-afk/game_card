package com.game.card.domain.model;

import java.util.List;

import com.game.card.domain.value_object.Posicion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    @OneToMany(mappedBy = "Tipo")
    private Tipo tipo;

    @Column(nullable = false)
    private String ataque;

    @Column(nullable = false)
    private String vida;

    @Column
    private String urlImg;

    @ManyToMany
    @JoinTable(name = "criatura_ataque", joinColumns = @JoinColumn(name = "criatura_id"), inverseJoinColumns = @JoinColumn(name = "ataque_id"))
    private List<Ataque> ataques;

    @Column(nullable = false)
    private Long valor;

    @Column(nullable = false)
    private Long velocidad;

    @Column
    @Enumerated(EnumType.STRING)
    private Posicion posicion;

    @ManyToMany(mappedBy = "mazo")
    private Mazo mazo;
}
