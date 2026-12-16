package edu.unam.modelo;

public enum EstadoCopia {
    DISPONIBLE("Disponible"),
    PRESTADA("Prestada"),
    PERDIDA("Perdida");

    private final String descripcion;

    EstadoCopia(String descripcion) {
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
