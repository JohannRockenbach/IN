package edu.unam.modelo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ValidacionesModeloTest {

    @Test
    void libroValidaCamposObligatoriosEnElModelo() {
        assertDoesNotThrow(() -> Libro.validarDatos("L1", "Título", "Editorial",
                "Autor", "Categoría", "ISBN", "Español"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Libro.validarDatos("L1", " ", "Editorial", "Autor",
                        "Categoría", "ISBN", "Español"));
        assertTrue(ex.getMessage().contains("título"));
        assertThrows(IllegalArgumentException.class,
                () -> Libro.validarDatos("L1", "Título", "Editorial", "Autor",
                        "Categoría", "", "Español"));
    }

    @Test
    void miembroValidaDatosYEstadoEnElModelo() {
        assertDoesNotThrow(() -> Miembro.validarDatos("u1", "clave", "Nombre", "Apellido"));
        assertThrows(IllegalArgumentException.class,
                () -> Miembro.validarDatos("u1", "", "Nombre", "Apellido"));
        assertThrows(IllegalArgumentException.class,
                () -> Miembro.validarDatos("u1", "clave", " ", "Apellido"));
        assertDoesNotThrow(() -> Miembro.validarEstado(EstadoMiembro.ALTA));
        assertThrows(IllegalArgumentException.class, () -> Miembro.validarEstado(null));
    }

    @Test
    void rackYCopiaValidanDatosEnElModelo() {
        assertDoesNotThrow(() -> Rack.validarDatos("R1", "Estantería A"));
        assertThrows(IllegalArgumentException.class, () -> Rack.validarDatos("R1", " "));

        Libro libro = new Libro("L1", "Título", "Editorial", "Autor", "Categoría", "ISBN", "Español");
        Rack rack = new Rack("R1", "Estantería A");
        assertDoesNotThrow(() -> Copia.validarDatos("C1", libro, rack, 100.0,
                TipoCopia.RUSTICA, EstadoCopia.DISPONIBLE));
        assertThrows(IllegalArgumentException.class, () -> Copia.validarDatos(
                "C1", libro, rack, 0, TipoCopia.RUSTICA, EstadoCopia.DISPONIBLE));
        assertThrows(IllegalArgumentException.class, () -> Copia.validarDatos(
                "C1", libro, rack, 100, null, EstadoCopia.DISPONIBLE));
        assertThrows(IllegalArgumentException.class, () -> Copia.validarDatos(
                "C1", null, rack, 100, TipoCopia.RUSTICA, EstadoCopia.DISPONIBLE));
        assertThrows(IllegalArgumentException.class, () -> Copia.validarEstadoEditable(EstadoCopia.PRESTADA));
        assertDoesNotThrow(() -> Copia.validarEstadoEditable(EstadoCopia.PERDIDA));
    }

    @Test
    void prestamoValidaFechasEnElModelo() {
        Usuario usuario = new Usuario("u1", "clave", "Nombre", "Apellido", EstadoMiembro.ALTA);
        Libro libro = new Libro("L1", "Título", "Editorial", "Autor", "Categoría", "ISBN", "Español");
        Rack rack = new Rack("R1", "Estantería A");
        Copia copia = new Copia("C1", libro, rack, 100.0, TipoCopia.RUSTICA);
        LocalDate hoy = LocalDate.of(2026, 6, 10);

        assertDoesNotThrow(() -> Prestamo.validarDatos(usuario, copia, hoy, hoy.plusDays(10)));
        assertThrows(IllegalArgumentException.class,
                () -> Prestamo.validarDatos(usuario, copia, hoy, hoy));
        assertThrows(IllegalArgumentException.class,
                () -> Prestamo.validarDatos(usuario, null, hoy, hoy.plusDays(10)));
    }
}
