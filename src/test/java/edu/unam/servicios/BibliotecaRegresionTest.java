package edu.unam.servicios;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import edu.unam.modelo.EstadoCopia;
import edu.unam.modelo.EstadoMiembro;
import edu.unam.modelo.Libro;
import edu.unam.modelo.Multa;
import edu.unam.modelo.TipoCopia;
import edu.unam.modelo.TipoMiembro;
import edu.unam.repositorio.Repositorio;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Pruebas de regresión de las reglas críticas de negocio.
 */
class BibliotecaRegresionTest {

    @TempDir
    Path tempDir;

    private EntityManagerFactory emf;
    private Repositorio repositorio;
    private Servicio servicio;

    @BeforeEach
    void setUp() {
        Map<String, String> props = new HashMap<>();
        props.put("jakarta.persistence.jdbc.url",
                "jdbc:sqlite:" + tempDir.resolve("regresion.db").toAbsolutePath());
        props.put("hibernate.hbm2ddl.auto", "update");
        emf = Persistence.createEntityManagerFactory("BibliotecaPU", props);
        repositorio = new Repositorio(emf);
        servicio = servicioEn(LocalDate.of(2026, 6, 10));
        servicio.agregarMiembro("u1", "clave123", "Juan", "Gómez", TipoMiembro.USUARIO, EstadoMiembro.ALTA);
        servicio.agregarRack("R1", "Estantería A");
        servicio.agregarLibro("L1", "Clean Code", "Prentice Hall", "Robert C. Martin",
                "Ingeniería de Software", "ISBN-1", "Inglés");
        servicio.agregarCopia("C1", "L1", "R1", 200.0, TipoCopia.TAPA_DURA);
        servicio.agregarCopia("REF", "L1", "R1", 900.0, TipoCopia.REFERENCIA);
    }

    @AfterEach
    void tearDown() {
        repositorio.cerrar();
        emf.close();
    }

    private Servicio servicioEn(LocalDate fecha) {
        Clock reloj = Clock.fixed(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        return new Servicio(repositorio, reloj);
    }

    // El total de disponibles no debe contar las copias de referencia.
    @Test
    void disponiblesDelLibroNoCuentaCopiasDeReferencia() {
        Libro libro = servicio.buscarLibro("L1");

        assertEquals(servicio.listarCopiasDisponiblesParaPrestamo().size(), libro.getCantidadDisponibles());
        assertEquals(1, libro.getCantidadDisponibles());
    }

    // El sexto préstamo se rechaza con el mensaje exacto y no modifica datos.
    @Test
    void sextoPrestamoSeRechazaConMensajeExactoSinModificarDatos() {
        for (int i = 2; i <= 6; i++) {
            servicio.agregarCopia("C" + i, "L1", "R1", 10.0, TipoCopia.RUSTICA);
        }
        for (int i = 1; i <= 5; i++) {
            servicio.tomarCopia("C" + i, "u1");
        }

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> servicio.tomarCopia("C6", "u1"));
        assertEquals("El miembro alcanzó el límite máximo de 5 préstamos simultáneos.", ex.getMessage());
        assertEquals(EstadoCopia.DISPONIBLE, servicio.buscarCopia("C6").getEstado());
        assertEquals(5, servicio.listarPrestamosActivosDeUsuario("u1").size());
    }

    // En la fecha de vencimiento sigue en término; al día siguiente bloquea.
    @Test
    void vencimientoEnDiezDiasEsEnTerminoAlVencerYBloqueaAlDiaSiguiente() {
        servicio.agregarCopia("C2", "L1", "R1", 10.0, TipoCopia.RUSTICA);
        servicio.tomarCopia("C1", "u1");
        assertEquals(LocalDate.of(2026, 6, 20),
                servicio.listarPrestamosActivosDeUsuario("u1").get(0).getFechaVencimiento());

        servicio = servicioEn(LocalDate.of(2026, 6, 20));
        assertDoesNotThrow(() -> servicio.tomarCopia("C2", "u1"));

        servicio = servicioEn(LocalDate.of(2026, 6, 21));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> servicio.tomarCopia("REF", "u1"));
        assertEquals("El miembro tiene préstamos vencidos sin devolver.", ex.getMessage());
    }

    // Multa = días de retraso por precio estimado de la copia.
    @Test
    void multaUnDiaTardeEsPrecioPorDias() {
        servicio.tomarCopia("C1", "u1");
        servicio = servicioEn(LocalDate.of(2026, 6, 21));

        Multa multa = servicio.devolverCopia("C1", "u1");

        assertEquals(1, multa.getDiasRetraso());
        assertEquals(200.0, multa.getMonto(), 0.0001);
        assertEquals(1, servicio.listarMultasDeUsuario("u1").size());
    }
}
