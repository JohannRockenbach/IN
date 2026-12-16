package edu.unam.vistas;

import java.time.LocalDate;
import java.util.List;

import edu.unam.modelo.Copia;
import edu.unam.modelo.Libro;
import edu.unam.modelo.Multa;
import edu.unam.modelo.Prestamo;
import edu.unam.modelo.Usuario;
import edu.unam.servicios.Servicio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Gestión de préstamos para el bibliotecario: registrar préstamos, registrar
 * devoluciones y consultar el historial por usuario o por copia.
 */
public class VistaPrestamos implements Vista {

    private final Servicio servicio;

    private ComboBox<Usuario> comboUsuario;
    private ComboBox<Copia> comboCopia;
    private TableView<Prestamo> tablaActivos;
    private ComboBox<Usuario> filtroUsuario;
    private ComboBox<Libro> filtroLibro;
    private ComboBox<Copia> filtroCopia;
    private TableView<Prestamo> tablaHistorial;
    private Label etiquetaHistorial;

    public VistaPrestamos(Servicio servicio) {
        this.servicio = servicio;
    }

    @Override
    public Parent obtenerVista() {
        // Registrar préstamo
        comboUsuario = new ComboBox<>();
        comboUsuario.setPromptText("Seleccione usuario");
        comboUsuario.setPrefWidth(240);
        comboCopia = new ComboBox<>();
        comboCopia.setPromptText("Seleccione copia disponible");
        comboCopia.setPrefWidth(320);
        Button botonPrestar = new Button("Registrar préstamo");
        botonPrestar.setOnAction(e -> prestar());
        HBox filaPrestamo = new HBox(8, new Label("Usuario:"), comboUsuario,
                new Label("Copia:"), comboCopia, botonPrestar);
        filaPrestamo.setAlignment(Pos.CENTER_LEFT);

        // Préstamos activos
        tablaActivos = new TableView<>();
        tablaActivos.setPrefHeight(200);
        tablaActivos.getColumns().add(crearColumna("N°",
                p -> p.getId() == null ? "" : String.valueOf(p.getId()), 50));
        tablaActivos.getColumns().add(crearColumna("Usuario",
                p -> p.getUsuario() == null ? "" : p.getUsuario().toString(), 190));
        tablaActivos.getColumns().add(crearColumna("Libro",
                p -> p.getCopia() != null && p.getCopia().getLibro() != null
                        ? p.getCopia().getLibro().getTitulo() : "", 200));
        tablaActivos.getColumns().add(crearColumna("Copia",
                p -> p.getCopia() == null ? "" : p.getCopia().getId(), 90));
        tablaActivos.getColumns().add(crearColumna("Préstamo",
                p -> p.getFechaPrestamo() == null ? "" : p.getFechaPrestamo().toString(), 100));
        tablaActivos.getColumns().add(crearColumna("Vencimiento",
                p -> p.getFechaVencimiento() == null ? "" : p.getFechaVencimiento().toString(), 100));
        tablaActivos.getColumns().add(crearColumna("Estado", this::estadoPrestamo, 130));
        Button botonDevolver = new Button("Registrar devolución seleccionada");
        botonDevolver.setOnAction(e -> devolver());
        HBox filaDevolucion = new HBox(10, botonDevolver);
        filaDevolucion.setAlignment(Pos.CENTER_LEFT);

        // Historial con filtros
        filtroUsuario = new ComboBox<>();
        filtroUsuario.setPromptText("Todos los usuarios");
        filtroUsuario.setPrefWidth(240);
        filtroLibro = new ComboBox<>();
        filtroLibro.setPromptText("Todos los libros");
        filtroLibro.setPrefWidth(220);
        filtroCopia = new ComboBox<>();
        filtroCopia.setPromptText("Todas las copias");
        filtroCopia.setPrefWidth(260);
        Button botonConsultar = new Button("Consultar");
        botonConsultar.setOnAction(e -> consultarHistorial());
        Button botonLimpiarFiltros = new Button("Limpiar filtros");
        botonLimpiarFiltros.setOnAction(e -> {
            filtroUsuario.setValue(null);
            filtroLibro.setValue(null);
            filtroCopia.setValue(null);
            consultarHistorial();
        });
        HBox filaFiltros = new HBox(8, new Label("Usuario:"), filtroUsuario,
                new Label("Libro:"), filtroLibro,
                new Label("Copia:"), filtroCopia, botonConsultar, botonLimpiarFiltros);
        filaFiltros.setAlignment(Pos.CENTER_LEFT);

        etiquetaHistorial = new Label("Historial: 0 préstamos");
        tablaHistorial = new TableView<>();
        tablaHistorial.setPrefHeight(190);
        tablaHistorial.getColumns().add(crearColumna("N°",
                p -> p.getId() == null ? "" : String.valueOf(p.getId()), 50));
        tablaHistorial.getColumns().add(crearColumna("Usuario",
                p -> p.getUsuario() == null ? "" : p.getUsuario().toString(), 190));
        tablaHistorial.getColumns().add(crearColumna("Libro",
                p -> p.getCopia() != null && p.getCopia().getLibro() != null
                        ? p.getCopia().getLibro().getTitulo() : "", 200));
        tablaHistorial.getColumns().add(crearColumna("Copia",
                p -> p.getCopia() == null ? "" : p.getCopia().getId(), 90));
        tablaHistorial.getColumns().add(crearColumna("Préstamo",
                p -> p.getFechaPrestamo() == null ? "" : p.getFechaPrestamo().toString(), 100));
        tablaHistorial.getColumns().add(crearColumna("Vencimiento",
                p -> p.getFechaVencimiento() == null ? "" : p.getFechaVencimiento().toString(), 100));
        tablaHistorial.getColumns().add(crearColumna("Devolución",
                p -> p.getFechaDevolucion() == null ? "Pendiente" : p.getFechaDevolucion().toString(), 100));
        tablaHistorial.getColumns().add(crearColumna("Estado", this::estadoPrestamo, 130));

        VBox raiz = new VBox(10,
                new Label("Registrar préstamo"), filaPrestamo,
                new Label("Préstamos activos"), tablaActivos, filaDevolucion,
                new Label("Historial de préstamos"), filaFiltros, etiquetaHistorial, tablaHistorial);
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
        return "En término";
    }

    private void prestar() {
        Usuario usuario = comboUsuario.getValue();
        Copia copia = comboCopia.getValue();
        if (usuario == null || copia == null) {
            mostrarError("Préstamo", "Seleccione un usuario y una copia disponible.");
            return;
        }
        try {
            Prestamo prestamo = servicio.tomarCopia(copia.getId(), usuario.getId());
            mostrarInfo("Préstamo registrado",
                    "Usuario: " + usuario + "\nCopia: " + copia.getId()
                    + "\nVencimiento: " + prestamo.getFechaVencimiento());
            refrescar();
        } catch (IllegalArgumentException ex) {
            mostrarError("Préstamo", ex.getMessage());
        }
    }

    private void devolver() {
        Prestamo prestamo = tablaActivos.getSelectionModel().getSelectedItem();
        if (prestamo == null) {
            mostrarError("Devolución", "Seleccione un préstamo activo de la tabla.");
            return;
        }
        try {
            Multa multa = servicio.devolverCopia(
                    prestamo.getCopia().getId(), prestamo.getUsuario().getId());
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

    private void consultarHistorial() {
        Usuario usuario = filtroUsuario.getValue();
        Libro libro = filtroLibro.getValue();
        Copia copia = filtroCopia.getValue();
        List<Prestamo> prestamos;
        if (usuario != null) {
            prestamos = servicio.listarPrestamosDeUsuario(usuario.getId());
        } else if (libro != null) {
            prestamos = servicio.listarPrestamosDeLibro(libro.getId());
        } else if (copia != null) {
            prestamos = servicio.listarPrestamosDeCopia(copia.getId());
        } else {
            prestamos = servicio.listarTodosPrestamos();
        }
        if (libro != null) {
            String idLibro = libro.getId();
            prestamos = prestamos.stream()
                    .filter(p -> p.getCopia() != null && p.getCopia().getLibro() != null
                            && p.getCopia().getLibro().getId().equals(idLibro))
                    .toList();
        }
        if (copia != null) {
            String idCopia = copia.getId();
            prestamos = prestamos.stream()
                    .filter(p -> p.getCopia() != null && p.getCopia().getId().equals(idCopia))
                    .toList();
        }
        tablaHistorial.getItems().setAll(prestamos);
        etiquetaHistorial.setText("Historial: " + prestamos.size() + " préstamo(s)");
    }

    @Override
    public void refrescar() {
        if (tablaActivos == null) {
            return;
        }
        comboUsuario.getItems().setAll(servicio.listarUsuarios());
        comboCopia.getItems().setAll(servicio.listarCopiasDisponiblesParaPrestamo());
        filtroUsuario.getItems().setAll(servicio.listarUsuarios());
        filtroLibro.getItems().setAll(servicio.listarLibros());
        filtroCopia.getItems().setAll(servicio.listarCopias());
        tablaActivos.getItems().setAll(servicio.listarPrestamosActivos());
        consultarHistorial();
    }
}
