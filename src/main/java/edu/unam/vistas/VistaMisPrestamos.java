package edu.unam.vistas;

import java.time.LocalDate;

import edu.unam.modelo.Multa;
import edu.unam.modelo.Prestamo;
import edu.unam.modelo.Usuario;
import edu.unam.servicios.Servicio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Lista los préstamos del usuario autenticado (activos e historial) y permite
 * registrar la devolución de un préstamo activo.
 */
public class VistaMisPrestamos implements Vista {

    private final Servicio servicio;
    private final Usuario usuario;
    private TableView<Prestamo> tabla;

    public VistaMisPrestamos(Servicio servicio, Usuario usuario) {
        this.servicio = servicio;
        this.usuario = usuario;
    }

    @Override
    public Parent obtenerVista() {
        tabla = new TableView<>();
        tabla.setPrefHeight(420);
        tabla.getColumns().add(crearColumna("N°", p -> p.getId() == null ? "" : String.valueOf(p.getId()), 50));
        tabla.getColumns().add(crearColumna("Libro",
                p -> p.getCopia() != null && p.getCopia().getLibro() != null
                        ? p.getCopia().getLibro().getTitulo() : "", 220));
        tabla.getColumns().add(crearColumna("Copia",
                p -> p.getCopia() == null ? "" : p.getCopia().getId(), 90));
        tabla.getColumns().add(crearColumna("Fecha préstamo",
                p -> p.getFechaPrestamo() == null ? "" : p.getFechaPrestamo().toString(), 110));
        tabla.getColumns().add(crearColumna("Vencimiento",
                p -> p.getFechaVencimiento() == null ? "" : p.getFechaVencimiento().toString(), 110));
        tabla.getColumns().add(crearColumna("Devolución",
                p -> p.getFechaDevolucion() == null ? "Pendiente" : p.getFechaDevolucion().toString(), 110));
        tabla.getColumns().add(crearColumna("Estado", this::estadoPrestamo, 130));

        Button botonDevolver = new Button("Devolver préstamo seleccionado");
        botonDevolver.setOnAction(e -> devolver());
        HBox acciones = new HBox(10, botonDevolver, new Label(
                "Límite: " + usuario.getMaximoPrestamos() + " préstamos · "
                + usuario.getMaximoDiasPrestamo() + " días por préstamo"));
        acciones.setAlignment(Pos.CENTER_LEFT);

        VBox raiz = new VBox(10, tabla, acciones);
        raiz.setPadding(new Insets(10));
        refrescar();
        return raiz;
    }

    private String estadoPrestamo(Prestamo prestamo) {
        if (!prestamo.estaActivo()) {
            return "Devuelto";
        }
        LocalDate hoy = LocalDate.now();
        if (prestamo.estaVencido(hoy)) {
            return "Vencido (" + prestamo.diasRetraso(hoy) + " días)";
        }
        return "Activo";
    }

    private void devolver() {
        Prestamo prestamo = tabla.getSelectionModel().getSelectedItem();
        if (prestamo == null) {
            mostrarError("Devolución", "Seleccione un préstamo de la tabla.");
            return;
        }
        if (!prestamo.estaActivo()) {
            mostrarError("Devolución", "El préstamo seleccionado ya fue devuelto.");
            return;
        }
        try {
            Multa multa = servicio.devolverCopia(prestamo.getCopia().getId(), usuario.getId());
            if (multa != null) {
                mostrarInfo("Devolución con multa",
                        "Devolución registrada con " + multa.getDiasRetraso()
                        + " día(s) de retraso.\nMulta generada: $"
                        + formatearMonto(multa.getMonto()));
            } else {
                mostrarInfo("Devolución", "Devolución registrada en término. No se generó multa.");
            }
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Devolución", ex.getMessage());
        }
    }

    @Override
    public void refrescar() {
        if (tabla != null) {
            tabla.getItems().setAll(servicio.listarPrestamosDeUsuario(usuario.getId()));
        }
    }
}
