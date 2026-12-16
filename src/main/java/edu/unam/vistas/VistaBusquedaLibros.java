package edu.unam.vistas;

import java.util.List;

import edu.unam.modelo.Copia;
import edu.unam.modelo.Libro;
import edu.unam.modelo.Miembro;
import edu.unam.modelo.Prestamo;
import edu.unam.modelo.Usuario;
import edu.unam.servicios.Servicio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Búsqueda de libros por título, autor y categoría temática, y visualización
 * de las copias de cada libro. Un usuario puede sacar una copia desde aquí.
 */
public class VistaBusquedaLibros implements Vista {

    private final Servicio servicio;
    private final Miembro miembro;

    private TextField entradaTitulo;
    private TextField entradaAutor;
    private TextField entradaCategoria;
    private TableView<Libro> tablaLibros;
    private TableView<Copia> tablaCopias;
    private Label etiquetaResultados;

    public VistaBusquedaLibros(Servicio servicio, Miembro miembro) {
        this.servicio = servicio;
        this.miembro = miembro;
    }

    @Override
    public Parent obtenerVista() {
        entradaTitulo = new TextField();
        entradaTitulo.setPromptText("Título");
        entradaAutor = new TextField();
        entradaAutor.setPromptText("Autor");
        entradaCategoria = new TextField();
        entradaCategoria.setPromptText("Categoría temática");

        Button botonBuscar = new Button("Buscar");
        botonBuscar.setOnAction(e -> buscar());
        Button botonLimpiar = new Button("Limpiar");
        botonLimpiar.setOnAction(e -> {
            entradaTitulo.clear();
            entradaAutor.clear();
            entradaCategoria.clear();
            buscar();
        });

        HBox filtros = new HBox(8, new Label("Título:"), entradaTitulo,
                new Label("Autor:"), entradaAutor,
                new Label("Categoría:"), entradaCategoria, botonBuscar, botonLimpiar);
        filtros.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(entradaTitulo, Priority.ALWAYS);
        HBox.setHgrow(entradaAutor, Priority.ALWAYS);
        HBox.setHgrow(entradaCategoria, Priority.ALWAYS);

        etiquetaResultados = new Label("Resultados: 0");

        tablaLibros = new TableView<>();
        tablaLibros.setPrefHeight(260);
        tablaLibros.getColumns().add(crearColumna("Id", l -> l.getId(), 70));
        tablaLibros.getColumns().add(crearColumna("Título", l -> l.getTitulo(), 190));
        tablaLibros.getColumns().add(crearColumna("Autor(es)", l -> l.getAutores(), 180));
        tablaLibros.getColumns().add(crearColumna("Categoría", l -> l.getCategoria(), 140));
        tablaLibros.getColumns().add(crearColumna("Editorial", l -> l.getEditorial(), 130));
        tablaLibros.getColumns().add(crearColumna("ISBN", l -> l.getIsbn(), 140));
        tablaLibros.getColumns().add(crearColumna("Idioma", l -> l.getIdioma(), 80));
        tablaLibros.getColumns().add(crearColumna("Copias", l -> String.valueOf(l.getCantidadCopias()), 60));
        tablaLibros.getColumns().add(crearColumna("Disponibles", l -> String.valueOf(l.getCantidadDisponibles()), 80));
        tablaLibros.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> cargarCopias(seleccionado));

        tablaCopias = new TableView<>();
        tablaCopias.setPrefHeight(210);
        tablaCopias.getColumns().add(crearColumna("Id copia", c -> c.getId(), 90));
        tablaCopias.getColumns().add(crearColumna("Rack",
                c -> c.getRack() == null ? "" : c.getRack().toString(), 220));
        tablaCopias.getColumns().add(crearColumna("Tipo",
                c -> c.getTipo() == null ? "" : c.getTipo().getDescripcion(), 120));
        tablaCopias.getColumns().add(crearColumna("Estado",
                c -> c.getEstado() == null ? "" : c.getEstado().getDescripcion(), 100));
        tablaCopias.getColumns().add(crearColumna("Precio estimado",
                c -> "$" + formatearMonto(c.getPrecio()), 110));
        tablaCopias.getColumns().add(crearColumna("Prestable",
                c -> c.puedePrestarse() ? "Sí" : "No", 80));

        VBox raiz = new VBox(10, filtros, etiquetaResultados, tablaLibros,
                new Label("Copias del libro seleccionado:"), tablaCopias);
        raiz.setPadding(new Insets(10));

        if (miembro instanceof Usuario) {
            Button botonSacar = new Button("Sacar copia seleccionada");
            botonSacar.setOnAction(e -> sacarCopia());
            HBox acciones = new HBox(10, botonSacar);
            acciones.setAlignment(Pos.CENTER_LEFT);
            raiz.getChildren().add(acciones);
            if (!miembro.estaActivo()) {
                Label aviso = new Label("Su estado es BAJA: puede buscar libros, pero no solicitar préstamos.");
                aviso.setStyle("-fx-text-fill: #b00020;");
                raiz.getChildren().add(aviso);
            }
        }

        refrescar();
        return raiz;
    }

    private void buscar() {
        List<Libro> resultados = servicio.buscarLibros(
                entradaTitulo.getText(), entradaAutor.getText(), entradaCategoria.getText());
        tablaLibros.getItems().setAll(resultados);
        etiquetaResultados.setText("Resultados: " + resultados.size());
        tablaCopias.getItems().clear();
    }

    private void cargarCopias(Libro libro) {
        if (libro == null) {
            tablaCopias.getItems().clear();
            return;
        }
        Libro actual = servicio.buscarLibro(libro.getId());
        if (actual == null) {
            tablaCopias.getItems().clear();
            return;
        }
        tablaCopias.getItems().setAll(actual.getCopias());
    }

    private void sacarCopia() {
        Libro libro = tablaLibros.getSelectionModel().getSelectedItem();
        Copia copia = tablaCopias.getSelectionModel().getSelectedItem();
        if (libro == null || copia == null) {
            mostrarError("Préstamo", "Seleccione un libro y una de sus copias.");
            return;
        }
        try {
            Prestamo prestamo = servicio.tomarCopia(copia.getId(), miembro.getId());
            mostrarInfo("Préstamo registrado",
                    "Copia: " + copia.getId()
                    + "\nFecha de préstamo: " + prestamo.getFechaPrestamo()
                    + "\nFecha de vencimiento: " + prestamo.getFechaVencimiento());
            String idLibro = libro.getId();
            buscar();
            seleccionarLibro(idLibro);
        } catch (IllegalArgumentException ex) {
            mostrarError("Préstamo", ex.getMessage());
        }
    }

    private void seleccionarLibro(String idLibro) {
        for (Libro libro : tablaLibros.getItems()) {
            if (libro.getId().equals(idLibro)) {
                tablaLibros.getSelectionModel().select(libro);
                return;
            }
        }
    }

    @Override
    public void refrescar() {
        if (tablaLibros == null) {
            return;
        }
        String idSeleccionado = tablaLibros.getSelectionModel().getSelectedItem() == null
                ? null : tablaLibros.getSelectionModel().getSelectedItem().getId();
        buscar();
        if (idSeleccionado != null) {
            seleccionarLibro(idSeleccionado);
        }
    }
}
