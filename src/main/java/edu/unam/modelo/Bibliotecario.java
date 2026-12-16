package edu.unam.modelo;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Miembro encargado de la gestión del catálogo, los miembros y los préstamos.
 */
@Entity
@DiscriminatorValue("BIBLIOTECARIO")
public class Bibliotecario extends Miembro {

    public Bibliotecario() {
        super();
    }

    public Bibliotecario(String id, String clave, String nombre, String apellido, EstadoMiembro estado) {
        super(id, clave, nombre, apellido, estado);
    }

    @Override
    public TipoMiembro getTipo() {
        return TipoMiembro.BIBLIOTECARIO;
    }
}
