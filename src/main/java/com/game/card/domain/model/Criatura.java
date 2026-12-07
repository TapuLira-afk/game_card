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
    @Column(name = "id")
    private long id;

    @Column(nullable = false, name = "nombre")
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "tipo_id")
    private Tipo tipo;

    @Column(nullable = false, name = "nivel_ataque")
    private int nivelAtaque;

    @Column(nullable = false, name = "nivel_defensa")
    private int nivelDefensa;

    @Column(nullable = false, name = "vida")
    private Long vida;

    @Column(name = "url_img")
    private String urlImg;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "criatura_ataque", joinColumns = @JoinColumn(name = "criatura_id"), inverseJoinColumns = @JoinColumn(name = "ataque_id"))
    private List<Ataque> ataques;

    @Column(nullable = false, name = "valor")
    private Long valor;

    @Column(name = "posicion")
    @Enumerated(EnumType.STRING)
    private Posicion posicion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mazo_id")
    private Mazo mazo;

    @PrePersist
    private void prePersist() {
        aplicarPosicion();
        recalcularValor();
    }

    @PreUpdate
    private void preUpdate() {
        aplicarPosicion();
        recalcularValor();
    }

    private void aplicarPosicion() {
        if (this.posicion == null) {
            this.posicion = Posicion.ATAQUE;
        }
    }

    private void recalcularValor() {
        long v = this.vida == null ? 0L : this.vida;
        this.valor = (long) this.nivelAtaque + this.nivelDefensa + v / 3;
    }
}