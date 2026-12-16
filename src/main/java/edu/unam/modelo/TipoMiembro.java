package edu.unam.modelo;

public enum TipoMiembro {
    USUARIO("Usuario"),
    BIBLIOTECARIO("Bibliotecario");

    private final String descripcion;

    TipoMiembro(String descripcion) {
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
