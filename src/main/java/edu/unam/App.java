package edu.unam;

import edu.unam.modelo.Miembro;
import edu.unam.repositorio.Repositorio;
import edu.unam.servicios.DatosIniciales;
import edu.unam.servicios.Servicio;
import edu.unam.vistas.VistaLogin;
import edu.unam.vistas.VistaPrincipal;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Punto de entrada de la aplicación JavaFX.
 * Arma las capas: EntityManagerFactory → Repositorio → Servicio → Vistas.
 */
public class App extends Application {

    private EntityManagerFactory emf;
    private Repositorio repositorio;
    private Servicio servicio;
    private Stage stage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        emf = Persistence.createEntityManagerFactory("BibliotecaPU");
        repositorio = new Repositorio(emf);
        servicio = new Servicio(repositorio);
        DatosIniciales.cargarSiVacio(servicio);
        mostrarLogin();
    }

    private void mostrarLogin() {
        VistaLogin vistaLogin = new VistaLogin(servicio, this::mostrarPrincipal);
        Scene escena = new Scene(vistaLogin.obtenerVista(), 460, 300);
        stage.setScene(escena);
        stage.setTitle("Biblioteca - Ingreso");
        stage.setResizable(false);
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }

    private void mostrarPrincipal(Miembro miembro) {
        VistaPrincipal vistaPrincipal = new VistaPrincipal(servicio, miembro, this::mostrarLogin);
        Scene escena = new Scene(vistaPrincipal.obtenerVista(), 1280, 760);
        stage.setScene(escena);
        stage.setTitle("Biblioteca - " + miembro.getApellido() + ", " + miembro.getNombre());
        stage.setResizable(true);
        stage.setWidth(1280);
        stage.setHeight(760);
        stage.centerOnScreen();
        stage.show();
    }

    @Override
    public void stop() {
        if (repositorio != null) {
            repositorio.cerrar();
        }
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
