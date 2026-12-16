package edu.unam.vistas;

import java.util.HashMap;
import java.util.Map;

import edu.unam.modelo.Bibliotecario;
import edu.unam.modelo.Miembro;
import edu.unam.modelo.Usuario;
import edu.unam.servicios.Servicio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Ventana principal luego del ingreso. Muestra las pestañas habilitadas
 * según el rol del miembro autenticado.
 */
public class VistaPrincipal implements Vista {

    private final Servicio servicio;
    private final Miembro miembro;
    private final Runnable alCerrarSesion;
    private final Map<Tab, Vista> vistasPorTab = new HashMap<>();
    private TabPane pestanas;

    public VistaPrincipal(Servicio servicio, Miembro miembro, Runnable alCerrarSesion) {
        this.servicio = servicio;
        this.miembro = miembro;
        this.alCerrarSesion = alCerrarSesion;
    }

    @Override
    public Parent obtenerVista() {
        Label etiquetaUsuario = new Label("Conectado como: " + miembro.getApellido() + ", "
                + miembro.getNombre() + " (" + miembro.getTipo() + ") — Estado: "
                + miembro.getEstado());
        etiquetaUsuario.setStyle("-fx-font-weight: bold;");
        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);
        Button botonCerrarSesion = new Button("Cerrar sesión");
        botonCerrarSesion.setOnAction(e -> alCerrarSesion.run());
        HBox encabezado = new HBox(10, etiquetaUsuario, espaciador, botonCerrarSesion);
        encabezado.setPadding(new Insets(10));
        encabezado.setAlignment(Pos.CENTER_LEFT);

        pestanas = new TabPane();
        pestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        agregarPestana("Buscar libros", new VistaBusquedaLibros(servicio, miembro));

        if (miembro instanceof Usuario usuario) {
            agregarPestana("Mis préstamos", new VistaMisPrestamos(servicio, usuario));
            agregarPestana("Mis multas", new VistaMultas(servicio, usuario.getId()));
        } else if (miembro instanceof Bibliotecario) {
            agregarPestana("Libros", new VistaLibros(servicio));
            agregarPestana("Copias", new VistaCopias(servicio));
            agregarPestana("Racks", new VistaRacks(servicio));
            agregarPestana("Miembros", new VistaMiembros(servicio, miembro));
            agregarPestana("Préstamos", new VistaPrestamos(servicio));
            agregarPestana("Multas", new VistaMultas(servicio, null));
        }

        pestanas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nueva) -> {
            if (nueva != null) {
                Vista vista = vistasPorTab.get(nueva);
                if (vista != null) {
                    vista.refrescar();
                }
            }
        });

        BorderPane raiz = new BorderPane();
        raiz.setTop(encabezado);
        raiz.setCenter(pestanas);
        return raiz;
    }

    private void agregarPestana(String titulo, Vista vista) {
        Tab tab = new Tab(titulo, vista.obtenerVista());
        vistasPorTab.put(tab, vista);
        pestanas.getTabs().add(tab);
    }
}
