package edu.unam.modelo;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Multa generada por una devolución fuera de término.
 * Su gestión (pago, condonación, etc.) pertenece a otro sistema.
 */
@Entity
@Table(name = "multas")
public class Multa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "copia_id", nullable = false)
    private Copia copia;

    @Column(name = "dias_retraso", nullable = false)
    private int diasRetraso;

    @Column(name = "monto", nullable = false)
    private double monto;

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDate fechaGeneracion;

    public Multa() {
    }

    public Multa(Usuario usuario, Copia copia, int diasRetraso, double monto, LocalDate fechaGeneracion) {
        this.usuario = usuario;
        this.copia = copia;
        this.diasRetraso = diasRetraso;
        this.monto = monto;
        this.fechaGeneracion = fechaGeneracion;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Copia getCopia() {
        return copia;
    }

    public int getDiasRetraso() {
        return diasRetraso;
    }

    public double getMonto() {
        return monto;
    }

    public LocalDate getFechaGeneracion() {
        return fechaGeneracion;
    }

    public String getTituloLibro() {
        return copia == null || copia.getLibro() == null ? "" : copia.getLibro().getTitulo();
    }

    @Override
    public String toString() {
        return "Multa #" + id + " - " + usuario + " - $" + monto;
    }
}
