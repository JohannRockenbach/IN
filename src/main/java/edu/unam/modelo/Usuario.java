package edu.unam.modelo;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Miembro que puede solicitar préstamos de copias.
 */
@Entity
@DiscriminatorValue("USUARIO")
public class Usuario extends Miembro {

    public static final int MAXIMO_PRESTAMOS = 5;
    public static final int MAXIMO_DIAS_PRESTAMO = 10;

    public Usuario() {
        super();
    }

    public Usuario(String id, String clave, String nombre, String apellido, EstadoMiembro estado) {
        super(id, clave, nombre, apellido, estado);
    }

    public int getMaximoPrestamos() {
        return MAXIMO_PRESTAMOS;
    }

    public int getMaximoDiasPrestamo() {
        return MAXIMO_DIAS_PRESTAMO;
    }

    @Override
    public TipoMiembro getTipo() {
        return TipoMiembro.USUARIO;
    }
}
