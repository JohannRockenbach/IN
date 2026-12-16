package edu.unam.vistas;

import edu.unam.modelo.Rack;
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
 * ABM de racks (ubicaciones).
 */
public class VistaRacks implements Vista {

    private final Servicio servicio;

    private TableView<Rack> tabla;
    private TextField entradaId;
    private TextField entradaDescripcion;

    public VistaRacks(Servicio servicio) {
        this.servicio = servicio;
    }

    @Override
    public Parent obtenerVista() {
        entradaId = new TextField();
        entradaDescripcion = new TextField();

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(8);
        formulario.add(new Label("Id:"), 0, 0);
        formulario.add(entradaId, 1, 0);
        formulario.add(new Label("Descripción:"), 0, 1);
        formulario.add(entradaDescripcion, 1, 1);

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
        tabla.getColumns().add(crearColumna("Id", r -> r.getId(), 100));
        tabla.getColumns().add(crearColumna("Descripción", r -> r.getDescripcion(), 420));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                entradaId.setText(seleccionado.getId());
                entradaId.setDisable(true);
                entradaDescripcion.setText(seleccionado.getDescripcion());
            }
        });

        VBox raiz = new VBox(10,
                new Label("ABM de Racks (seleccione un rack para editarlo)"),
                tabla, acciones, formulario);
        raiz.setPadding(new Insets(10));
        refrescar();
        return raiz;
    }

    private void limpiar() {
        if (tabla == null) {
            return;
        }
        tabla.getSelectionModel().clearSelection();
        entradaId.setDisable(false);
        entradaId.clear();
        entradaDescripcion.clear();
    }

    private void guardar() {
        Rack seleccionado = tabla.getSelectionModel().getSelectedItem();
        try {
            if (seleccionado == null) {
                servicio.agregarRack(entradaId.getText(), entradaDescripcion.getText());
            } else {
                servicio.editarRack(seleccionado.getId(), entradaDescripcion.getText());
            }
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Racks", ex.getMessage());
        }
    }

    private void eliminar() {
        Rack seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Racks", "Seleccione un rack de la tabla.");
            return;
        }
        try {
            servicio.eliminarRack(seleccionado.getId());
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Racks", ex.getMessage());
        }
    }

    @Override
    public void refrescar() {
        if (tabla == null) {
            return;
        }
        tabla.getItems().setAll(servicio.listarRacks());
        limpiar();
    }
}
