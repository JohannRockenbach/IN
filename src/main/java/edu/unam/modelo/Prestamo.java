package edu.unam.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Préstamo de una copia a un usuario. Es la fuente única de las fechas
 * del préstamo y del titular de la copia.
 */
@Entity
@Table(name = "prestamos")
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "copia_id", nullable = false)
    private Copia copia;

    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDate fechaPrestamo;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(name = "fecha_devolucion")
    private LocalDate fechaDevolucion;

    public Prestamo() {
    }

    public Prestamo(Usuario usuario, Copia copia, LocalDate fechaPrestamo, LocalDate fechaVencimiento) {
        this.usuario = usuario;
        this.copia = copia;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaVencimiento = fechaVencimiento;
    }

    public static void validarDatos(Usuario usuario, Copia copia,
                                    LocalDate fechaPrestamo, LocalDate fechaVencimiento) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario del préstamo es obligatorio.");
        }
        if (copia == null) {
            throw new IllegalArgumentException("La copia del préstamo es obligatoria.");
        }
        if (fechaPrestamo == null || fechaVencimiento == null) {
            throw new IllegalArgumentException("Las fechas del préstamo son obligatorias.");
        }
        if (!fechaVencimiento.isAfter(fechaPrestamo)) {
            throw new IllegalArgumentException(
                    "La fecha de vencimiento debe ser posterior a la fecha de préstamo.");
        }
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

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public boolean estaActivo() {
        return fechaDevolucion == null;
    }

    public boolean estaVencido(LocalDate fechaReferencia) {
        return estaActivo() && fechaVencimiento.isBefore(fechaReferencia);
    }

    /**
     * Cantidad de días de retraso respecto de la fecha de vencimiento.
     * Devuelve 0 si la devolución es en término o anterior al vencimiento.
     */
    public long diasRetraso(LocalDate fechaDevolucion) {
        if (fechaDevolucion == null || !fechaDevolucion.isAfter(fechaVencimiento)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(fechaVencimiento, fechaDevolucion);
    }

    /**
     * Importe de la multa: días de retraso por el precio estimado de la copia.
     */
    public double calcularMulta(LocalDate fechaDevolucion) {
        return diasRetraso(fechaDevolucion) * copia.getPrecio();
    }

    @Override
    public String toString() {
        return "Préstamo #" + id + " - " + copia + " - " + usuario;
    }
}
