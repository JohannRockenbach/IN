package edu.unam.modelo;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Libro del catálogo. Un libro puede tener varias copias.
 */
@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "editorial", nullable = false, length = 200)
    private String editorial;

    @Column(name = "autores", nullable = false, length = 300)
    private String autores;

    @Column(name = "categoria", nullable = false, length = 150)
    private String categoria;

    @Column(name = "isbn", nullable = false, length = 50)
    private String isbn;

    @Column(name = "idioma", nullable = false, length = 50)
    private String idioma;

    @OneToMany(mappedBy = "libro", fetch = FetchType.EAGER)
    private List<Copia> copias = new ArrayList<>();

    public Libro() {
    }

    public Libro(String id, String titulo, String editorial, String autores,
                 String categoria, String isbn, String idioma) {
        this.id = id;
        this.titulo = titulo;
        this.editorial = editorial;
        this.autores = autores;
        this.categoria = categoria;
        this.isbn = isbn;
        this.idioma = idioma;
    }

    public static void validarDatos(String id, String titulo, String editorial, String autores,
                                    String categoria, String isbn, String idioma) {
        requerido(id, "id");
        requerido(titulo, "título");
        requerido(editorial, "editorial");
        requerido(autores, "autor(es)");
        requerido(categoria, "categoría temática");
        requerido(isbn, "ISBN");
        requerido(idioma, "idioma");
    }

    private static void requerido(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
    }

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public String getAutores() {
        return autores;
    }

    public void setAutores(String autores) {
        this.autores = autores;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        this.idioma = idioma;
    }

    public List<Copia> getCopias() {
        return copias;
    }

    public void agregarCopia(Copia copia) {
        if (!copias.contains(copia)) {
            copias.add(copia);
        }
        copia.setLibro(this);
    }

    public void quitarCopia(Copia copia) {
        copias.remove(copia);
    }

    /**
     * Copias que pueden prestarse: disponibles y que no sean de referencia.
     */
    public List<Copia> obtenerCopiasDisponibles() {
        List<Copia> disponibles = new ArrayList<>();
        for (Copia copia : copias) {
            if (copia.puedePrestarse()) {
                disponibles.add(copia);
            }
        }
        return disponibles;
    }

    public int getCantidadCopias() {
        return copias.size();
    }

    public int getCantidadDisponibles() {
        return obtenerCopiasDisponibles().size();
    }

    public String mostrarDetalle() {
        return "Libro: " + titulo + " | Autor(es): " + autores
                + " | Editorial: " + editorial + " | Categoría: " + categoria
                + " | ISBN: " + isbn + " | Idioma: " + idioma
                + " | Copias: " + getCantidadCopias();
    }

    @Override
    public String toString() {
        return id + " - " + titulo;
    }
}
