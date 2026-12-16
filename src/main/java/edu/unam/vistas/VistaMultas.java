package edu.unam.vistas;

import java.util.List;

import edu.unam.modelo.Multa;
import edu.unam.servicios.Servicio;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

/**
 * Consulta de multas generadas. Si idUsuario es null muestra todas
 * (vista del bibliotecario); si no, solo las del usuario indicado.
 */
public class VistaMultas implements Vista {

    private final Servicio servicio;
    private final String idUsuario;
    private TableView<Multa> tabla;

    public VistaMultas(Servicio servicio, String idUsuario) {
        this.servicio = servicio;
        this.idUsuario = idUsuario;
    }

    @Override
    public Parent obtenerVista() {
        tabla = new TableView<>();
        tabla.setPrefHeight(420);
        tabla.getColumns().add(crearColumna("N°", m -> m.getId() == null ? "" : String.valueOf(m.getId()), 50));
        tabla.getColumns().add(crearColumna("Usuario",
                m -> m.getUsuario() == null ? "" : m.getUsuario().toString(), 190));
        tabla.getColumns().add(crearColumna("Libro", Multa::getTituloLibro, 200));
        tabla.getColumns().add(crearColumna("Copia",
                m -> m.getCopia() == null ? "" : m.getCopia().getId(), 90));
        tabla.getColumns().add(crearColumna("Días de retraso",
                m -> String.valueOf(m.getDiasRetraso()), 100));
        tabla.getColumns().add(crearColumna("Monto",
                m -> "$" + formatearMonto(m.getMonto()), 100));
        tabla.getColumns().add(crearColumna("Fecha de generación",
                m -> m.getFechaGeneracion() == null ? "" : m.getFechaGeneracion().toString(), 140));

        Label nota = new Label(
                "La gestión de pagos de multas corresponde a otro sistema; aquí solo se generan y consultan.");
        nota.setStyle("-fx-text-fill: #555555;");

        VBox raiz = new VBox(10, tabla, nota);
        raiz.setPadding(new Insets(10));
        refrescar();
        return raiz;
    }

    @Override
    public void refrescar() {
        if (tabla == null) {
            return;
        }
        List<Multa> multas = idUsuario == null
                ? servicio.listarMultas()
                : servicio.listarMultasDeUsuario(idUsuario);
        tabla.getItems().setAll(multas);
    }
}
