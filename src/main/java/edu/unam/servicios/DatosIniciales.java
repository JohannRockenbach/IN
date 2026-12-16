package edu.unam.servicios;

import edu.unam.modelo.EstadoMiembro;
import edu.unam.modelo.TipoCopia;
import edu.unam.modelo.TipoMiembro;

/**
 * Carga datos de demostración la primera vez que se ejecuta la aplicación
 * (base vacía). Facilita probar el sistema en la defensa del integrador.
 */
public final class DatosIniciales {

    private DatosIniciales() {
    }

    public static void cargarSiVacio(Servicio servicio) {
        if (!servicio.listarMiembros().isEmpty()) {
            return;
        }
        try {
            servicio.agregarMiembro("admin", "admin123", "Ana", "Pérez",
                    TipoMiembro.BIBLIOTECARIO, EstadoMiembro.ALTA);
            servicio.agregarMiembro("12345678", "usuario123", "Juan", "Gómez",
                    TipoMiembro.USUARIO, EstadoMiembro.ALTA);
            servicio.agregarMiembro("87654321", "baja123", "María", "López",
                    TipoMiembro.USUARIO, EstadoMiembro.BAJA);

            servicio.agregarRack("R1", "Estantería A - Literatura");
            servicio.agregarRack("R2", "Estantería B - Técnica");

            servicio.agregarLibro("L001", "Cien años de soledad", "Sudamericana",
                    "Gabriel García Márquez", "Novela", "978-987-566-101-1", "Español");
            servicio.agregarLibro("L002", "Clean Code", "Prentice Hall",
                    "Robert C. Martin", "Ingeniería de Software", "978-013-235-088-4", "Inglés");
            servicio.agregarLibro("L003", "El principito", "Salamandra",
                    "Antoine de Saint-Exupéry", "Infantil", "978-84-9838-061-6", "Español");

            servicio.agregarCopia("R1-1", "L001", "R1", 1500.0, TipoCopia.RUSTICA);
            servicio.agregarCopia("R1-2", "L001", "R1", 1500.0, TipoCopia.RUSTICA);
            servicio.agregarCopia("R2-1", "L002", "R2", 2200.0, TipoCopia.TAPA_DURA);
            servicio.agregarCopia("R2-2", "L002", "R2", 900.0, TipoCopia.REFERENCIA);
            servicio.agregarCopia("R1-3", "L003", "R1", 1200.0, TipoCopia.AUDIOLIBRO);
            servicio.agregarCopia("R1-4", "L003", "R1", 800.0, TipoCopia.ELECTRONICO);
        } catch (IllegalArgumentException e) {
            System.err.println("No se pudieron cargar los datos iniciales: " + e.getMessage());
        }
    }
}
