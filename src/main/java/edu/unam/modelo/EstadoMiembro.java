package edu.unam.modelo;

public enum EstadoMiembro {
    ALTA("Alta"),
    BAJA("Baja");

    private final String descripcion;

    EstadoMiembro(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
