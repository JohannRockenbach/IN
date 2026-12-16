package edu.unam.vistas;

import edu.unam.modelo.Libro;
import edu.unam.servicios.Servicio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * ABM de libros del catálogo.
 */
public class VistaLibros implements Vista {

    private final Servicio servicio;

    private TableView<Libro> tabla;
    private TextField entradaId;
    private TextField entradaTitulo;
    private TextField entradaEditorial;
    private TextField entradaAutores;
    private TextField entradaCategoria;
    private TextField entradaIsbn;
    private TextField entradaIdioma;

    public VistaLibros(Servicio servicio) {
        this.servicio = servicio;
    }

    @Override
    public Parent obtenerVista() {
        entradaId = new TextField();
        entradaTitulo = new TextField();
        entradaEditorial = new TextField();
        entradaAutores = new TextField();
        entradaCategoria = new TextField();
        entradaIsbn = new TextField();
        entradaIdioma = new TextField();

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(8);
        formulario.add(new Label("Id:"), 0, 0);
        formulario.add(entradaId, 1, 0);
        formulario.add(new Label("Título:"), 2, 0);
        formulario.add(entradaTitulo, 3, 0);
        formulario.add(new Label("Editorial:"), 0, 1);
        formulario.add(entradaEditorial, 1, 1);
        formulario.add(new Label("Autor(es):"), 2, 1);
        formulario.add(entradaAutores, 3, 1);
        formulario.add(new Label("Categoría temática:"), 0, 2);
        formulario.add(entradaCategoria, 1, 2);
        formulario.add(new Label("ISBN:"), 2, 2);
        formulario.add(entradaIsbn, 3, 2);
        formulario.add(new Label("Idioma:"), 0, 3);
        formulario.add(entradaIdioma, 1, 3);

        Button botonNuevo = new Button("Nuevo");
        botonNuevo.setOnAction(e -> limpiar());
        Button botonGuardar = new Button("Guardar");
        botonGuardar.setOnAction(e -> guardar());
        Button botonEliminar = new Button("Eliminar");
        botonEliminar.setOnAction(e -> eliminar());
        HBox acciones = new HBox(10, botonNuevo, botonGuardar, botonEliminar);
        acciones.setAlignment(Pos.CENTER_LEFT);

        tabla = new TableView<>();
        tabla.setPrefHeight(360);
        tabla.getColumns().add(crearColumna("Id", l -> l.getId(), 70));
        tabla.getColumns().add(crearColumna("Título", l -> l.getTitulo(), 190));
        tabla.getColumns().add(crearColumna("Editorial", l -> l.getEditorial(), 130));
        tabla.getColumns().add(crearColumna("Autor(es)", l -> l.getAutores(), 180));
        tabla.getColumns().add(crearColumna("Categoría", l -> l.getCategoria(), 140));
        tabla.getColumns().add(crearColumna("ISBN", l -> l.getIsbn(), 140));
        tabla.getColumns().add(crearColumna("Idioma", l -> l.getIdioma(), 80));
        tabla.getColumns().add(crearColumna("Copias", l -> String.valueOf(l.getCantidadCopias()), 60));
        tabla.getColumns().add(crearColumna("Disponibles", l -> String.valueOf(l.getCantidadDisponibles()), 80));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarSeleccion(seleccionado);
            }
        });

        VBox raiz = new VBox(10,
                new Label("ABM de Libros (seleccione un libro para editarlo)"),
                tabla, acciones, formulario);
        raiz.setPadding(new Insets(10));
        refrescar();
        return raiz;
    }

    private void cargarSeleccion(Libro libro) {
        entradaId.setText(libro.getId());
        entradaId.setDisable(true);
        entradaTitulo.setText(libro.getTitulo());
        entradaEditorial.setText(libro.getEditorial());
        entradaAutores.setText(libro.getAutores());
        entradaCategoria.setText(libro.getCategoria());
        entradaIsbn.setText(libro.getIsbn());
        entradaIdioma.setText(libro.getIdioma());
    }

    private void limpiar() {
        if (tabla == null) {
            return;
        }
        tabla.getSelectionModel().clearSelection();
        entradaId.setDisable(false);
        entradaId.clear();
        entradaTitulo.clear();
        entradaEditorial.clear();
        entradaAutores.clear();
        entradaCategoria.clear();
        entradaIsbn.clear();
        entradaIdioma.clear();
    }

    private void guardar() {
        Libro seleccionado = tabla.getSelectionModel().getSelectedItem();
        try {
            if (seleccionado == null) {
                servicio.agregarLibro(entradaId.getText(), entradaTitulo.getText(),
                        entradaEditorial.getText(), entradaAutores.getText(),
                        entradaCategoria.getText(), entradaIsbn.getText(), entradaIdioma.getText());
            } else {
                servicio.editarLibro(seleccionado.getId(), entradaTitulo.getText(),
                        entradaEditorial.getText(), entradaAutores.getText(),
                        entradaCategoria.getText(), entradaIsbn.getText(), entradaIdioma.getText());
            }
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Libros", ex.getMessage());
        }
    }

    private void eliminar() {
        Libro seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Libros", "Seleccione un libro de la tabla.");
            return;
        }
        try {
            servicio.eliminarLibro(seleccionado.getId());
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Libros", ex.getMessage());
        }
    }

    @Override
    public void refrescar() {
        if (tabla == null) {
            return;
        }
        tabla.getItems().setAll(servicio.listarLibros());
        limpiar();
    }
}
