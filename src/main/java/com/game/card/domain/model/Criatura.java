package com.game.card.domain.model;

import java.util.List;

import com.game.card.domain.value_object.Posicion;
import com.game.card.infraestructure.validation.OnFormulario;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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

    @Column(nullable = false, unique = true, length = 100, name = "nombre")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_id", nullable = false)
    @NotNull(message = "Debes elegir un elemento")
    private Tipo tipo;

    @Column(nullable = false, name = "nivel_ataque")
    @Min(value = 1, message = "El ataque debe estar entre 1 y 10", groups = OnFormulario.class)
    @Max(value = 10, message = "El ataque debe estar entre 1 y 10", groups = OnFormulario.class)
    private int nivelAtaque;

    @Column(nullable = false, name = "nivel_defensa")
    @Min(value = 1, message = "La defensa debe estar entre 1 y 10", groups = OnFormulario.class)
    @Max(value = 10, message = "La defensa debe estar entre 1 y 10", groups = OnFormulario.class)
    private int nivelDefensa;

    @Column(nullable = false, name = "vida")
    @Min(value = 1, message = "La vida debe estar entre 1 y 10", groups = OnFormulario.class)
    @Max(value = 10, message = "La vida debe estar entre 1 y 10", groups = OnFormulario.class)
    private Long vida;

    @Column(name = "url_img")
    @Size(max = 255, message = "La ruta de la imagen es demasiado larga")
    private String urlImg;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "criatura_ataque", joinColumns = @JoinColumn(name = "criatura_id"), inverseJoinColumns = @JoinColumn(name = "ataque_id"))
    @NotNull(message = "La criatura debe tener 3 ataques", groups = OnFormulario.class)
    @Size(min = 3, max = 3, message = "La criatura debe tener exactamente 3 ataques", groups = OnFormulario.class)
    private List<Ataque> ataques;
    @Column(nullable = false, name = "valor")
    private Long valor;

    @Column(name = "posicion")
    @Enumerated(EnumType.STRING)
    private Posicion posicion;

    @Column(name = "vida_inicial")
    @Min(value = 1, message = "La vida inicial debe estar entre 1 y 10", groups = OnFormulario.class)
    @Max(value = 10, message = "La vida inicial debe estar entre 1 y 10", groups = OnFormulario.class)
    private Long vidaInicial;

    @PrePersist
    private void prePersist() {
        if (this.vidaInicial == null) {
            this.vidaInicial = this.vida;
        }
        aplicarPosicion();
        recalcularValor();
    }

    @PreUpdate
    private void preUpdate() {
        if (this.vidaInicial == null) {
            this.vidaInicial = this.vida;
        }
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
        this.valor = (long) this.nivelAtaque + this.nivelDefensa + v;
    }
}