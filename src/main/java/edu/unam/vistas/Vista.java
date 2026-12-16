package edu.unam.vistas;

import java.util.Locale;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TableColumn;

/**
 * Contrato común de las vistas JavaFX.
 */
public interface Vista {

    Parent obtenerVista();

    /**
     * Recarga los datos de la vista (se invoca al seleccionar una pestaña o
     * luego de una operación).
     */
    default void refrescar() {
    }

    default void mostrarAlerta(AlertType tipo, String titulo, String cabecera, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecera);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    default void mostrarInfo(String titulo, String mensaje) {
        mostrarAlerta(AlertType.INFORMATION, titulo, titulo, mensaje);
    }

    default void mostrarError(String titulo, String mensaje) {
        mostrarAlerta(AlertType.ERROR, titulo, "Error", mensaje);
    }

    default <S> TableColumn<S, String> crearColumna(String titulo, Function<S, String> valor, double ancho) {
        TableColumn<S, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(celda -> new ReadOnlyStringWrapper(valor.apply(celda.getValue())));
        columna.setPrefWidth(ancho);
        return columna;
    }

    default String formatearMonto(double monto) {
        return String.format(Locale.US, "%.2f", monto);
    }
}
