package edu.unam.modelo;

public enum TipoCopia {
    TAPA_DURA("Tapa dura"),
    RUSTICA("Rústica"),
    AUDIOLIBRO("Audiolibro"),
    ELECTRONICO("Libro electrónico"),
    REFERENCIA("Referencia");

    private final String descripcion;

    TipoCopia(String descripcion) {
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
