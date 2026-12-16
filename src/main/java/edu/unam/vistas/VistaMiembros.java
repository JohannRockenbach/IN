package edu.unam.vistas;

import edu.unam.modelo.EstadoMiembro;
import edu.unam.modelo.Miembro;
import edu.unam.modelo.TipoMiembro;
import edu.unam.servicios.Servicio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * ABM de miembros (usuarios y bibliotecarios).
 */
public class VistaMiembros implements Vista {

    private final Servicio servicio;
    private final Miembro miembroConectado;

    private TableView<Miembro> tabla;
    private TextField entradaId;
    private PasswordField entradaClave;
    private TextField entradaNombre;
    private TextField entradaApellido;
    private ComboBox<TipoMiembro> comboTipo;
    private ComboBox<EstadoMiembro> comboEstado;

    public VistaMiembros(Servicio servicio, Miembro miembroConectado) {
        this.servicio = servicio;
        this.miembroConectado = miembroConectado;
    }

    @Override
    public Parent obtenerVista() {
        entradaId = new TextField();
        entradaClave = new PasswordField();
        entradaNombre = new TextField();
        entradaApellido = new TextField();
        comboTipo = new ComboBox<>();
        comboTipo.getItems().setAll(TipoMiembro.values());
        comboTipo.setValue(TipoMiembro.USUARIO);
        comboEstado = new ComboBox<>();
        comboEstado.getItems().setAll(EstadoMiembro.values());
        comboEstado.setValue(EstadoMiembro.ALTA);

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(8);
        formulario.add(new Label("Id:"), 0, 0);
        formulario.add(entradaId, 1, 0);
        formulario.add(new Label("Clave:"), 2, 0);
        formulario.add(entradaClave, 3, 0);
        formulario.add(new Label("Nombre:"), 0, 1);
        formulario.add(entradaNombre, 1, 1);
        formulario.add(new Label("Apellido:"), 2, 1);
        formulario.add(entradaApellido, 3, 1);
        formulario.add(new Label("Tipo:"), 0, 2);
        formulario.add(comboTipo, 1, 2);
        formulario.add(new Label("Estado:"), 2, 2);
        formulario.add(comboEstado, 3, 2);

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
        tabla.getColumns().add(crearColumna("Id", m -> m.getId(), 100));
        tabla.getColumns().add(crearColumna("Nombre", m -> m.getNombre(), 150));
        tabla.getColumns().add(crearColumna("Apellido", m -> m.getApellido(), 150));
        tabla.getColumns().add(crearColumna("Tipo",
                m -> m.getTipo() == null ? "" : m.getTipo().getDescripcion(), 110));
        tabla.getColumns().add(crearColumna("Estado",
                m -> m.getEstado() == null ? "" : m.getEstado().getDescripcion(), 90));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarSeleccion(seleccionado);
            }
        });

        VBox raiz = new VBox(10,
                new Label("ABM de Miembros (seleccione un miembro para editarlo; el tipo no se cambia al editar)"),
                tabla, acciones, formulario);
        raiz.setPadding(new Insets(10));
        refrescar();
        return raiz;
    }

    private void cargarSeleccion(Miembro miembro) {
        entradaId.setText(miembro.getId());
        entradaId.setDisable(true);
        entradaClave.setText(miembro.getClave());
        entradaNombre.setText(miembro.getNombre());
        entradaApellido.setText(miembro.getApellido());
        comboTipo.setValue(miembro.getTipo());
        comboTipo.setDisable(true);
        comboEstado.setValue(miembro.getEstado());
    }

    private void limpiar() {
        if (tabla == null) {
            return;
        }
        tabla.getSelectionModel().clearSelection();
        entradaId.setDisable(false);
        entradaId.clear();
        entradaClave.clear();
        entradaNombre.clear();
        entradaApellido.clear();
        comboTipo.setDisable(false);
        comboTipo.setValue(TipoMiembro.USUARIO);
        comboEstado.setValue(EstadoMiembro.ALTA);
    }

    private void guardar() {
        Miembro seleccionado = tabla.getSelectionModel().getSelectedItem();
        try {
            if (seleccionado == null) {
                servicio.agregarMiembro(entradaId.getText(), entradaClave.getText(),
                        entradaNombre.getText(), entradaApellido.getText(),
                        comboTipo.getValue(), comboEstado.getValue());
            } else {
                servicio.editarMiembro(seleccionado.getId(), entradaClave.getText(),
                        entradaNombre.getText(), entradaApellido.getText(), comboEstado.getValue());
            }
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Miembros", ex.getMessage());
        }
    }

    private void eliminar() {
        Miembro seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Miembros", "Seleccione un miembro de la tabla.");
            return;
        }
        if (seleccionado.getId().equals(miembroConectado.getId())) {
            mostrarError("Miembros", "No puede eliminar el miembro con el que está conectado.");
            return;
        }
        try {
            servicio.eliminarMiembro(seleccionado.getId());
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Miembros", ex.getMessage());
        }
    }

    @Override
    public void refrescar() {
        if (tabla == null) {
            return;
        }
        tabla.getItems().setAll(servicio.listarMiembros());
        limpiar();
    }
}
