package edu.unam.vistas;

import edu.unam.modelo.Copia;
import edu.unam.modelo.EstadoCopia;
import edu.unam.modelo.Libro;
import edu.unam.modelo.Rack;
import edu.unam.modelo.TipoCopia;
import edu.unam.servicios.Servicio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * ABM de copias de libros.
 */
public class VistaCopias implements Vista {

    private final Servicio servicio;

    private TableView<Copia> tabla;
    private TextField entradaId;
    private ComboBox<Libro> comboLibro;
    private ComboBox<Rack> comboRack;
    private ComboBox<TipoCopia> comboTipo;
    private ComboBox<EstadoCopia> comboEstado;
    private TextField entradaPrecio;

    public VistaCopias(Servicio servicio) {
        this.servicio = servicio;
    }

    @Override
    public Parent obtenerVista() {
        entradaId = new TextField();
        comboLibro = new ComboBox<>();
        comboLibro.setPrefWidth(280);
        comboRack = new ComboBox<>();
        comboRack.setPrefWidth(220);
        comboTipo = new ComboBox<>();
        comboTipo.getItems().setAll(TipoCopia.values());
        comboEstado = new ComboBox<>();
        comboEstado.getItems().setAll(EstadoCopia.values());
        entradaPrecio = new TextField();
        entradaPrecio.setPromptText("Ej.: 1500.50 o 1500,50");

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(8);
        formulario.add(new Label("Id copia:"), 0, 0);
        formulario.add(entradaId, 1, 0);
        formulario.add(new Label("Libro:"), 2, 0);
        formulario.add(comboLibro, 3, 0);
        formulario.add(new Label("Rack:"), 0, 1);
        formulario.add(comboRack, 1, 1);
        formulario.add(new Label("Tipo:"), 2, 1);
        formulario.add(comboTipo, 3, 1);
        formulario.add(new Label("Estado:"), 0, 2);
        formulario.add(comboEstado, 1, 2);
        formulario.add(new Label("Precio estimado:"), 2, 2);
        formulario.add(entradaPrecio, 3, 2);

        Button botonNuevo = new Button("Nuevo");
        botonNuevo.setOnAction(e -> limpiar());
        Button botonGuardar = new Button("Guardar");
        botonGuardar.setOnAction(e -> guardar());
        Button botonEliminar = new Button("Eliminar");
        botonEliminar.setOnAction(e -> eliminar());
        HBox acciones = new HBox(10, botonNuevo, botonGuardar, botonEliminar);
        acciones.setAlignment(Pos.CENTER_LEFT);

        tabla = new TableView<>();
        tabla.setPrefHeight(330);
        tabla.getColumns().add(crearColumna("Id", c -> c.getId(), 80));
        tabla.getColumns().add(crearColumna("Libro",
                c -> c.getLibro() == null ? "" : c.getLibro().getTitulo(), 200));
        tabla.getColumns().add(crearColumna("Rack",
                c -> c.getRack() == null ? "" : c.getRack().toString(), 200));
        tabla.getColumns().add(crearColumna("Tipo",
                c -> c.getTipo() == null ? "" : c.getTipo().getDescripcion(), 120));
        tabla.getColumns().add(crearColumna("Estado",
                c -> c.getEstado() == null ? "" : c.getEstado().getDescripcion(), 100));
        tabla.getColumns().add(crearColumna("Precio estimado",
                c -> "$" + formatearMonto(c.getPrecio()), 110));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarSeleccion(seleccionado);
            }
        });

        VBox raiz = new VBox(10,
                new Label("ABM de Copias (estado Prestada se asigna automáticamente al prestar)"),
                tabla, acciones, formulario);
        raiz.setPadding(new Insets(10));
        refrescar();
        return raiz;
    }

    private void cargarSeleccion(Copia copia) {
        entradaId.setText(copia.getId());
        entradaId.setDisable(true);
        comboLibro.setValue(copia.getLibro());
        comboRack.setValue(copia.getRack());
        comboTipo.setValue(copia.getTipo());
        comboEstado.setValue(copia.getEstado());
        entradaPrecio.setText(formatearMonto(copia.getPrecio()));
    }

    private void limpiar() {
        if (tabla == null) {
            return;
        }
        tabla.getSelectionModel().clearSelection();
        entradaId.setDisable(false);
        entradaId.clear();
        comboLibro.setValue(null);
        comboRack.setValue(null);
        comboTipo.setValue(null);
        comboEstado.setValue(EstadoCopia.DISPONIBLE);
        entradaPrecio.clear();
    }

    private void guardar() {
        Copia seleccionado = tabla.getSelectionModel().getSelectedItem();
        Libro libro = comboLibro.getValue();
        Rack rack = comboRack.getValue();
        TipoCopia tipo = comboTipo.getValue();
        EstadoCopia estado = comboEstado.getValue();
        try {
            double precio = parsearPrecio(entradaPrecio.getText());
            if (libro == null || rack == null || tipo == null) {
                throw new IllegalArgumentException("Complete libro, rack y tipo de copia.");
            }
            if (seleccionado == null) {
                servicio.agregarCopia(entradaId.getText(), libro.getId(), rack.getId(), precio, tipo);
            } else {
                if (estado == null) {
                    throw new IllegalArgumentException("El estado de la copia es obligatorio.");
                }
                servicio.editarCopia(seleccionado.getId(), libro.getId(), rack.getId(), precio, tipo, estado);
            }
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Copias", ex.getMessage());
        }
    }

    private static double parsearPrecio(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("El precio estimado debe ser un número válido.");
        }
        String limpio = texto.trim().replace(" ", "");
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El precio estimado debe ser un número válido.");
        }
        boolean tieneComa = limpio.contains(",");
        boolean tienePunto = limpio.contains(".");
        String normalizado;
        if (tieneComa && tienePunto) {
            if (limpio.lastIndexOf(',') > limpio.lastIndexOf('.')) {
                normalizado = limpio.replace(".", "").replace(',', '.');
            } else {
                normalizado = limpio.replace(",", "");
            }
        } else if (tieneComa) {
            normalizado = limpio.matches("^[1-9]\\d{0,2}(,\\d{3})+$")
                    ? limpio.replace(",", "") : limpio.replace(',', '.');
        } else if (tienePunto) {
            normalizado = limpio.matches("^[1-9]\\d{0,2}(\\.\\d{3})+$")
                    ? limpio.replace(".", "") : limpio;
        } else {
            normalizado = limpio;
        }
        if (!normalizado.matches("^\\d+(\\.\\d+)?$")) {
            throw new IllegalArgumentException("El precio estimado debe ser un número válido.");
        }
        try {
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El precio estimado debe ser un número válido.");
        }
    }

    private void eliminar() {
        Copia seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Copias", "Seleccione una copia de la tabla.");
            return;
        }
        try {
            servicio.eliminarCopia(seleccionado.getId());
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Copias", ex.getMessage());
        }
    }

    @Override
    public void refrescar() {
        if (tabla == null) {
            return;
        }
        comboLibro.getItems().setAll(servicio.listarLibros());
        comboRack.getItems().setAll(servicio.listarRacks());
        tabla.getItems().setAll(servicio.listarCopias());
        limpiar();
    }
}
