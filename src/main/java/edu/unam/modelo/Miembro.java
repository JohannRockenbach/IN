package edu.unam.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Miembro de la biblioteca. Puede ser un usuario o un bibliotecario.
 */
@Entity
@Table(name = "miembros")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_miembro", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Miembro {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "clave", nullable = false, length = 100)
    private String clave;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 100)
    private String apellido;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoMiembro estado = EstadoMiembro.ALTA;

    protected Miembro() {
    }

    protected Miembro(String id, String clave, String nombre, String apellido, EstadoMiembro estado) {
        this.id = id;
        this.clave = clave;
        this.nombre = nombre;
        this.apellido = apellido;
        this.estado = estado == null ? EstadoMiembro.ALTA : estado;
    }

    public static void validarDatos(String id, String clave, String nombre, String apellido) {
        requerido(id, "id");
        requerido(clave, "clave");
        requerido(nombre, "nombre");
        requerido(apellido, "apellido");
    }

    public static void validarEstado(EstadoMiembro estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del miembro es obligatorio.");
        }
    }

    private static void requerido(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
    }

    public String getId() {
        return id;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public EstadoMiembro getEstado() {
        return estado;
    }

    public void setEstado(EstadoMiembro estado) {
        this.estado = estado;
    }

    public boolean estaActivo() {
        return estado == EstadoMiembro.ALTA;
    }

    public abstract TipoMiembro getTipo();

    @Override
    public String toString() {
        return id + " - " + apellido + ", " + nombre;
    }
}
