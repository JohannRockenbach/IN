package edu.unam.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Ubicación física donde se encuentran las copias dentro de la biblioteca.
 */
@Entity
@Table(name = "racks")
public class Rack {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;

    public Rack() {
    }

    public Rack(String id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public static void validarDatos(String id, String descripcion) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo id es obligatorio.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo descripción es obligatorio.");
        }
    }

    public String getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return id + " - " + descripcion;
    }
}
