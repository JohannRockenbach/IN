package edu.unam.vistas;

import java.util.function.Consumer;

import edu.unam.modelo.Miembro;
import edu.unam.servicios.Servicio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Pantalla de ingreso: valida id y clave de un miembro (usuario o bibliotecario).
 */
public class VistaLogin implements Vista {

    private final Servicio servicio;
    private final Consumer<Miembro> alIngresar;

    public VistaLogin(Servicio servicio, Consumer<Miembro> alIngresar) {
        this.servicio = servicio;
        this.alIngresar = alIngresar;
    }

    @Override
    public Parent obtenerVista() {
        Label titulo = new Label("Sistema de Gestión de Biblioteca");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label subtitulo = new Label("Ingrese con su id y clave de miembro");

        TextField entradaId = new TextField();
        entradaId.setPromptText("Id de miembro (DNI / legajo)");
        PasswordField entradaClave = new PasswordField();
        entradaClave.setPromptText("Clave");

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);
        formulario.setAlignment(Pos.CENTER);
        formulario.add(new Label("Id:"), 0, 0);
        formulario.add(entradaId, 1, 0);
        formulario.add(new Label("Clave:"), 0, 1);
        formulario.add(entradaClave, 1, 1);

        Button botonIngresar = new Button("Ingresar");
        botonIngresar.setDefaultButton(true);
        Runnable intentarIngreso = () -> {
            try {
                Miembro miembro = servicio.autenticar(entradaId.getText(), entradaClave.getText());
                alIngresar.accept(miembro);
            } catch (IllegalArgumentException ex) {
                mostrarAlerta(AlertType.ERROR, "Ingreso", "No se pudo ingresar", ex.getMessage());
            }
        };
        botonIngresar.setOnAction(e -> intentarIngreso.run());
        entradaClave.setOnAction(e -> intentarIngreso.run());

        Label ayuda = new Label("Datos de demostración: admin / admin123  ·  12345678 / usuario123");
        ayuda.setWrapText(true);
        ayuda.setStyle("-fx-text-fill: #555555; -fx-font-size: 11px;");

        VBox raiz = new VBox(12, titulo, subtitulo, formulario, botonIngresar, ayuda);
        raiz.setPadding(new Insets(24));
        raiz.setAlignment(Pos.CENTER);
        return raiz;
    }
}
