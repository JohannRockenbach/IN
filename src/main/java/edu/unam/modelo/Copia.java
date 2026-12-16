package edu.unam.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Ejemplar concreto de un libro, ubicado en un rack y con un tipo y estado.
 */
@Entity
@Table(name = "copias")
public class Copia {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;

    @ManyToOne(optional = false)
    @JoinColumn(name = "rack_id", nullable = false)
    private Rack rack;

    @Column(name = "precio", nullable = false)
    private double precio;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoCopia tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoCopia estado = EstadoCopia.DISPONIBLE;

    public Copia() {
    }

    public Copia(String id, Libro libro, Rack rack, double precio, TipoCopia tipo) {
        this.id = id;
        this.libro = libro;
        this.rack = rack;
        this.precio = precio;
        this.tipo = tipo;
        this.estado = EstadoCopia.DISPONIBLE;
    }

    public static void validarDatos(String id, Libro libro, Rack rack, double precio,
                                    TipoCopia tipo, EstadoCopia estado) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo id es obligatorio.");
        }
        if (libro == null) {
            throw new IllegalArgumentException("No existe el libro indicado.");
        }
        if (rack == null) {
            throw new IllegalArgumentException("No existe el rack indicado.");
        }
        if (Double.isNaN(precio) || Double.isInfinite(precio) || precio <= 0) {
            throw new IllegalArgumentException("El precio estimado debe ser mayor que cero.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de copia es obligatorio.");
        }
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la copia es obligatorio.");
        }
    }

    public static void validarEstadoEditable(EstadoCopia estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la copia es obligatorio.");
        }
        if (estado == EstadoCopia.PRESTADA) {
            throw new IllegalArgumentException(
                    "El estado Prestada se asigna automáticamente al registrar un préstamo.");
        }
    }

    public String getId() {
        return id;
    }

    public Libro getLibro() {
        return libro;
    }

    public void setLibro(Libro libro) {
        this.libro = libro;
    }

    public Rack getRack() {
        return rack;
    }

    public void setRack(Rack rack) {
        this.rack = rack;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public TipoCopia getTipo() {
        return tipo;
    }

    public void setTipo(TipoCopia tipo) {
        this.tipo = tipo;
    }

    public EstadoCopia getEstado() {
        return estado;
    }

    public void setEstado(EstadoCopia estado) {
        this.estado = estado;
    }

    public boolean esDeReferencia() {
        return tipo == TipoCopia.REFERENCIA;
    }

    public boolean estaDisponible() {
        return estado == EstadoCopia.DISPONIBLE;
    }

    public boolean puedePrestarse() {
        return estaDisponible() && !esDeReferencia();
    }

    @Override
    public String toString() {
        String titulo = libro == null ? "" : libro.getTitulo();
        return id + " - " + titulo + " (" + (tipo == null ? "" : tipo.getDescripcion()) + ")";
    }
}
