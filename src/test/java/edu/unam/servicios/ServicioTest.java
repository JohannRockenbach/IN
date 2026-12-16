package edu.unam.servicios;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import edu.unam.modelo.Bibliotecario;
import edu.unam.modelo.Copia;
import edu.unam.modelo.EstadoCopia;
import edu.unam.modelo.EstadoMiembro;
import edu.unam.modelo.Libro;
import edu.unam.modelo.Miembro;
import edu.unam.modelo.Multa;
import edu.unam.modelo.Prestamo;
import edu.unam.modelo.TipoCopia;
import edu.unam.modelo.TipoMiembro;
import edu.unam.modelo.Usuario;
import edu.unam.repositorio.Repositorio;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

class ServicioTest {

    @TempDir
    Path tempDir;

    private EntityManagerFactory emf;
    private Repositorio repositorio;
    private Servicio servicio;
    private RelojFijo reloj;

    @BeforeEach
    void setUp() {
        reloj = new RelojFijo(LocalDate.of(2026, 6, 10));
        emf = Persistence.createEntityManagerFactory("BibliotecaPU", propiedadesPrueba("update"));
        repositorio = new Repositorio(emf);
        servicio = new Servicio(repositorio, reloj);
    }

    @AfterEach
    void tearDown() {
        if (repositorio != null) {
            repositorio.cerrar();
        }
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    private Map<String, String> propiedadesPrueba(String ddl) {
        Map<String, String> props = new HashMap<>();
        props.put("jakarta.persistence.jdbc.url",
                "jdbc:sqlite:" + tempDir.resolve("biblioteca-test.db").toAbsolutePath());
        props.put("hibernate.hbm2ddl.auto", ddl);
        props.put("hibernate.show_sql", "false");
        return props;
    }

    private void crearCatalogoBasico() {
        servicio.agregarRack("R1", "Estantería A");
        servicio.agregarLibro("L1", "Cien años de soledad", "Sudamericana",
                "Gabriel García Márquez", "Novela", "ISBN-1", "Español");
        servicio.agregarLibro("L2", "Clean Code", "Prentice Hall",
                "Robert C. Martin", "Ingeniería de Software", "ISBN-2", "Inglés");
        servicio.agregarCopia("C1", "L1", "R1", 100.50, TipoCopia.RUSTICA);
        servicio.agregarCopia("C2", "L2", "R1", 200.0, TipoCopia.TAPA_DURA);
    }

    private Usuario crearUsuario(String id, EstadoMiembro estado) {
        return (Usuario) servicio.agregarMiembro(id, "clave123", "Nombre", "Apellido",
                TipoMiembro.USUARIO, estado);
    }

    @Test
    void autenticaMiembrosPorIdYClaveYSegunRol() {
        servicio.agregarMiembro("admin", "admin123", "Ana", "Pérez",
                TipoMiembro.BIBLIOTECARIO, EstadoMiembro.ALTA);
        crearUsuario("u1", EstadoMiembro.ALTA);

        assertInstanceOf(Bibliotecario.class, servicio.autenticar("admin", "admin123"));
        assertInstanceOf(Usuario.class, servicio.autenticar("u1", "clave123"));
        assertThrows(IllegalArgumentException.class, () -> servicio.autenticar("u1", "incorrecta"));
        assertThrows(IllegalArgumentException.class, () -> servicio.autenticar("noexiste", "x"));
        assertThrows(IllegalArgumentException.class, () -> servicio.autenticar("", "x"));
        assertThrows(IllegalArgumentException.class, () -> servicio.autenticar("u1", " "));
    }

    @Test
    void buscaLibrosPorTituloAutorCategoriaYCombinado() {
        crearCatalogoBasico();

        assertEquals(1, servicio.buscarLibrosPorTitulo("cien").size());
        assertEquals("L1", servicio.buscarLibrosPorTitulo("CIEN").get(0).getId());
        assertEquals("L2", servicio.buscarLibrosPorAutor("martin").get(0).getId());
        assertEquals("L1", servicio.buscarLibrosPorCategoria("novela").get(0).getId());
        assertEquals("L1", servicio.buscarLibrosPorAutor("garcia").get(0).getId());
        assertEquals("L1", servicio.buscarLibrosPorTitulo("AÑOS").get(0).getId());
        assertEquals(2, servicio.buscarLibros("", "", "").size());
        assertEquals("L2", servicio.buscarLibros("clean", "", "").get(0).getId());
        assertEquals("L1", servicio.buscarLibros("", "gabriel", "novela").get(0).getId());
        assertTrue(servicio.buscarLibrosPorTitulo("inexistente").isEmpty());
    }

    @Test
    void abmLibroValidaCamposUnicidadYEliminacionConCopias() {
        crearCatalogoBasico();

        assertThrows(IllegalArgumentException.class, () -> servicio.agregarLibro("L1", "Otro",
                "Editorial", "Autor", "Categoría", "ISBN-9", "Español"));
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarLibro("L3", " ",
                "Editorial", "Autor", "Categoría", "ISBN-9", "Español"));
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarLibro("L3", "Título",
                "Editorial", "Autor", "Categoría", "ISBN-9", ""));

        servicio.editarLibro("L1", "Título editado", "Editorial", "Autor", "Categoría",
                "ISBN-X", "Español");
        assertEquals("Título Editado", servicio.buscarLibro("L1").getTitulo());
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarLibro("L1"));

        servicio.eliminarCopia("C1");
        servicio.eliminarLibro("L1");
        assertNull(servicio.buscarLibro("L1"));
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarLibro("L1"));
    }

    @Test
    void abmCopiaValidaPrecioDuplicadosReferenciaYEstado() {
        servicio.agregarRack("R1", "Rack 1");
        servicio.agregarLibro("L1", "Título", "Editorial", "Autor", "Categoría", "ISBN", "Español");

        assertThrows(IllegalArgumentException.class, () -> servicio.agregarCopia("C1", "L1", "R1", 0, TipoCopia.RUSTICA));
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarCopia("C1", "L1", "R1", -5, TipoCopia.RUSTICA));
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarCopia("C1", "L1", "R1", 10, null));
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarCopia("C1", "L1", "R99", 10, TipoCopia.RUSTICA));
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarCopia("C1", "L99", "R1", 10, TipoCopia.RUSTICA));

        servicio.agregarCopia("C1", "L1", "R1", 10, TipoCopia.RUSTICA);
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarCopia("C1", "L1", "R1", 10, TipoCopia.RUSTICA));

        servicio.editarCopia("C1", "L1", "R1", 25, TipoCopia.REFERENCIA, EstadoCopia.DISPONIBLE);
        assertTrue(servicio.buscarCopia("C1").esDeReferencia());
        assertThrows(IllegalArgumentException.class,
                () -> servicio.editarCopia("C1", "L1", "R1", 25, TipoCopia.REFERENCIA, EstadoCopia.PRESTADA));

        servicio.editarCopia("C1", "L1", "R1", 25, TipoCopia.REFERENCIA, EstadoCopia.PERDIDA);
        assertEquals(EstadoCopia.PERDIDA, servicio.buscarCopia("C1").getEstado());
    }

    @Test
    void prestaCopiaAsignaVencimientoDiezDiasYEstadoPrestado() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);

        Prestamo p = servicio.tomarCopia("C1", "u1");

        assertNotNull(p.getId());
        assertEquals(LocalDate.of(2026, 6, 10), p.getFechaPrestamo());
        assertEquals(LocalDate.of(2026, 6, 20), p.getFechaVencimiento());
        assertTrue(p.estaActivo());
        assertEquals(EstadoCopia.PRESTADA, servicio.buscarCopia("C1").getEstado());
        assertNotNull(servicio.buscarPrestamoActivoDeCopia("C1"));
        assertEquals(1, servicio.listarPrestamosActivosDeUsuario("u1").size());
        assertEquals(1, servicio.listarPrestamosDeUsuario("u1").size());
        assertEquals(1, servicio.listarPrestamosDeCopia("C1").size());
        assertEquals(1, servicio.listarPrestamosDeLibro("L1").size());
        assertTrue(servicio.listarPrestamosDeLibro("L2").isEmpty());
        assertEquals(1, servicio.listarPrestamosActivos().size());
        assertEquals(1, servicio.listarTodosPrestamos().size());
    }

    @Test
    void noPrestaCopiasDeReferenciaNiNoDisponibles() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        crearUsuario("u2", EstadoMiembro.ALTA);
        servicio.agregarCopia("REF", "L1", "R1", 100, TipoCopia.REFERENCIA);

        IllegalArgumentException referencia = assertThrows(IllegalArgumentException.class,
                () -> servicio.tomarCopia("REF", "u1"));
        assertTrue(referencia.getMessage().toLowerCase().contains("referencia"));
        assertEquals(EstadoCopia.DISPONIBLE, servicio.buscarCopia("REF").getEstado());

        servicio.tomarCopia("C1", "u1");
        assertThrows(IllegalArgumentException.class, () -> servicio.tomarCopia("C1", "u2"));

        servicio.editarCopia("C2", "L2", "R1", 200, TipoCopia.TAPA_DURA, EstadoCopia.PERDIDA);
        assertThrows(IllegalArgumentException.class, () -> servicio.tomarCopia("C2", "u1"));
    }

    @Test
    void limiteMaximoDeCincoCopiasPrestadas() {
        servicio.agregarRack("R1", "Rack 1");
        servicio.agregarLibro("L1", "Título", "Editorial", "Autor", "Categoría", "ISBN", "Español");
        crearUsuario("u1", EstadoMiembro.ALTA);
        for (int i = 1; i <= 6; i++) {
            servicio.agregarCopia("C" + i, "L1", "R1", 100, TipoCopia.RUSTICA);
        }

        for (int i = 1; i <= 5; i++) {
            servicio.tomarCopia("C" + i, "u1");
        }
        assertEquals(5, servicio.listarPrestamosActivosDeUsuario("u1").size());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> servicio.tomarCopia("C6", "u1"));
        assertTrue(ex.getMessage().contains("5"));
        assertEquals(EstadoCopia.DISPONIBLE, servicio.buscarCopia("C6").getEstado());
        assertEquals(5, servicio.listarPrestamosActivosDeUsuario("u1").size());
    }

    @Test
    void miembroDeBajaNoPuedeSacarCopias() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.BAJA);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> servicio.tomarCopia("C1", "u1"));
        assertTrue(ex.getMessage().toLowerCase().contains("baja"));
        assertEquals(EstadoCopia.DISPONIBLE, servicio.buscarCopia("C1").getEstado());
    }

    @Test
    void miembroConPrestamoVencidoNoPuedeSacarOtraCopiaHastaRegularizar() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        servicio.tomarCopia("C1", "u1");

        reloj.fijar(LocalDate.of(2026, 6, 21));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> servicio.tomarCopia("C2", "u1"));
        assertTrue(ex.getMessage().toLowerCase().contains("vencid"));

        Multa multa = servicio.devolverCopia("C1", "u1");
        assertNotNull(multa);
        assertEquals(1, multa.getDiasRetraso());
        assertEquals(100.50, multa.getMonto(), 0.001);

        assertDoesNotThrow(() -> servicio.tomarCopia("C2", "u1"));
    }

    @Test
    void enLaFechaDeVencimientoAunNoEstaVencido() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        servicio.tomarCopia("C1", "u1");

        reloj.fijar(LocalDate.of(2026, 6, 20));
        assertDoesNotThrow(() -> servicio.tomarCopia("C2", "u1"));
    }

    @Test
    void devolucionEnTerminoNoGeneraMultaYLiberaCopia() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        servicio.tomarCopia("C1", "u1");

        reloj.fijar(LocalDate.of(2026, 6, 20));
        Multa multa = servicio.devolverCopia("C1", "u1");

        assertNull(multa);
        Prestamo prestamo = servicio.listarPrestamosDeUsuario("u1").get(0);
        assertFalse(prestamo.estaActivo());
        assertEquals(LocalDate.of(2026, 6, 20), prestamo.getFechaDevolucion());
        assertEquals(EstadoCopia.DISPONIBLE, servicio.buscarCopia("C1").getEstado());
        assertTrue(servicio.listarMultas().isEmpty());
        assertTrue(servicio.listarPrestamosActivos().isEmpty());
    }

    @Test
    void devolucionTardiaGeneraMultaYConservaHistorial() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        servicio.tomarCopia("C1", "u1");

        reloj.fijar(LocalDate.of(2026, 6, 23));
        Multa multa = servicio.devolverCopia("C1", "u1");

        assertNotNull(multa);
        assertEquals(3, multa.getDiasRetraso());
        assertEquals(301.50, multa.getMonto(), 0.001);
        assertEquals(LocalDate.of(2026, 6, 23), multa.getFechaGeneracion());
        assertEquals("u1", multa.getUsuario().getId());
        assertEquals("C1", multa.getCopia().getId());
        assertEquals(EstadoCopia.DISPONIBLE, servicio.buscarCopia("C1").getEstado());

        assertEquals(1, servicio.listarMultasDeUsuario("u1").size());
        assertEquals(1, servicio.listarMultas().size());
        assertEquals(1, servicio.listarPrestamosDeCopia("C1").size());

        List<Prestamo> historial = servicio.listarPrestamosDeUsuario("u1");
        assertEquals(1, historial.size());
        assertFalse(historial.get(0).estaActivo());
        assertEquals(LocalDate.of(2026, 6, 23), historial.get(0).getFechaDevolucion());
        assertTrue(servicio.listarPrestamosActivosDeUsuario("u1").isEmpty());
        assertTrue(servicio.listarPrestamosActivos().isEmpty());
    }

    @Test
    void devolucionValidaPrestamoActivoYTitular() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        crearUsuario("u2", EstadoMiembro.ALTA);

        assertThrows(IllegalArgumentException.class, () -> servicio.devolverCopia("C1", "u1"));
        servicio.tomarCopia("C1", "u1");
        assertThrows(IllegalArgumentException.class, () -> servicio.devolverCopia("C1", "u2"));

        assertNull(servicio.devolverCopia("C1", "u1"));
        assertThrows(IllegalArgumentException.class, () -> servicio.devolverCopia("C1", "u1"));
    }

    @Test
    void abmMiembroValidaUnicidadDatosEdicionYEliminacion() {
        servicio.agregarMiembro("u1", "clave123", "Juan", "Gómez", TipoMiembro.USUARIO, EstadoMiembro.ALTA);

        assertThrows(IllegalArgumentException.class, () -> servicio.agregarMiembro("u1", "otra",
                "X", "Y", TipoMiembro.USUARIO, EstadoMiembro.ALTA));
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarMiembro("u2", "",
                "X", "Y", TipoMiembro.USUARIO, EstadoMiembro.ALTA));
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarMiembro("u2", "k",
                " ", "Y", TipoMiembro.USUARIO, EstadoMiembro.ALTA));

        servicio.editarMiembro("u1", "nueva123", "Juan Carlos", "Gómez", EstadoMiembro.BAJA);
        assertThrows(IllegalArgumentException.class, () -> servicio.autenticar("u1", "clave123"));
        Miembro miembro = servicio.autenticar("u1", "nueva123");
        assertEquals(EstadoMiembro.BAJA, miembro.getEstado());
        assertEquals("Juan Carlos", miembro.getNombre());

        servicio.eliminarMiembro("u1");
        assertNull(servicio.buscarMiembro("u1"));

        crearCatalogoBasico();
        crearUsuario("u3", EstadoMiembro.ALTA);
        servicio.tomarCopia("C1", "u3");
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarMiembro("u3"));
    }

    @Test
    void listarUsuariosExcluyeBibliotecariosYNoPrestaABibliotecarios() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        servicio.agregarMiembro("b1", "clave", "Biblio", "Uno",
                TipoMiembro.BIBLIOTECARIO, EstadoMiembro.ALTA);

        assertEquals(1, servicio.listarUsuarios().size());
        assertEquals("u1", servicio.listarUsuarios().get(0).getId());
        assertEquals(2, servicio.listarMiembros().size());
        assertThrows(IllegalArgumentException.class, () -> servicio.tomarCopia("C1", "b1"));
    }

    @Test
    void abmRackValidaUnicidadYEliminacionConCopias() {
        servicio.agregarRack("R1", "Rack 1");
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarRack("R1", "Otro"));
        assertThrows(IllegalArgumentException.class, () -> servicio.agregarRack("R2", " "));

        servicio.agregarLibro("L1", "Título", "Editorial", "Autor", "Categoría", "ISBN", "Español");
        servicio.agregarCopia("C1", "L1", "R1", 10, TipoCopia.RUSTICA);
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarRack("R1"));

        servicio.eliminarCopia("C1");
        servicio.eliminarRack("R1");
        assertTrue(servicio.listarRacks().isEmpty());
    }

    @Test
    void editarYEliminarCopiaSeBloqueaConPrestamoActivoOHistorial() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        servicio.tomarCopia("C1", "u1");

        assertThrows(IllegalArgumentException.class, () -> servicio.editarCopia(
                "C1", "L1", "R1", 999, TipoCopia.RUSTICA, EstadoCopia.PRESTADA));
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarCopia("C1"));

        servicio.devolverCopia("C1", "u1");
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarCopia("C1"));

        servicio.agregarCopia("C3", "L1", "R1", 50, TipoCopia.ELECTRONICO);
        servicio.eliminarCopia("C3");
        assertNull(servicio.buscarCopia("C3"));
    }

    @Test
    void listarCopiasDisponiblesParaPrestamoExcluyeReferenciaPerdidasYPrestadas() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        servicio.agregarCopia("REF", "L1", "R1", 100, TipoCopia.REFERENCIA);
        servicio.editarCopia("C2", "L2", "R1", 200, TipoCopia.TAPA_DURA, EstadoCopia.PERDIDA);

        List<Copia> disponibles = servicio.listarCopiasDisponiblesParaPrestamo();
        assertEquals(1, disponibles.size());
        assertEquals("C1", disponibles.get(0).getId());

        servicio.tomarCopia("C1", "u1");
        assertTrue(servicio.listarCopiasDisponiblesParaPrestamo().isEmpty());
    }

    @Test
    void normalizaFormatoDeTextosAlRegistrarYEditar() {
        Miembro miembro = servicio.agregarMiembro("u1", "clave123", "mariBeL", "pérez",
                TipoMiembro.USUARIO, EstadoMiembro.ALTA);
        assertEquals("Maribel", miembro.getNombre());
        assertEquals("Pérez", miembro.getApellido());

        servicio.agregarRack("R1", "  estantería   A ");
        assertEquals("Estantería A", servicio.listarRacks().get(0).getDescripcion());

        Libro libro = servicio.agregarLibro("L1", "cien AÑOS de soledad", "sudamericana",
                "gabriel GARCÍA márquez", "NOVELA", "ISBN-1", "español");
        assertEquals("Cien Años de Soledad", libro.getTitulo());
        assertEquals("Sudamericana", libro.getEditorial());
        assertEquals("Gabriel García Márquez", libro.getAutores());
        assertEquals("Novela", libro.getCategoria());
        assertEquals("Español", libro.getIdioma());

        servicio.editarMiembro("u1", "clave123", "juan   carlos", "gómez", EstadoMiembro.ALTA);
        assertEquals("Juan Carlos", servicio.buscarMiembro("u1").getNombre());
        assertEquals("Gómez", servicio.buscarMiembro("u1").getApellido());
    }

    @Test
    void losDatosPersistenAlReabrirLaBase() {
        crearCatalogoBasico();
        crearUsuario("u1", EstadoMiembro.ALTA);
        servicio.tomarCopia("C1", "u1");

        repositorio.cerrar();
        emf.close();

        emf = Persistence.createEntityManagerFactory("BibliotecaPU", propiedadesPrueba("update"));
        repositorio = new Repositorio(emf);
        servicio = new Servicio(repositorio, reloj);

        assertNotNull(servicio.autenticar("u1", "clave123"));
        assertEquals(2, servicio.buscarLibros("", "", "").size());
        assertEquals(1, servicio.listarPrestamosActivos().size());
        assertEquals(EstadoCopia.PRESTADA, servicio.buscarCopia("C1").getEstado());
    }

    private static class RelojFijo extends Clock {

        private final ZoneId zona = ZoneId.systemDefault();
        private Instant instante;

        RelojFijo(LocalDate fecha) {
            fijar(fecha);
        }

        void fijar(LocalDate fecha) {
            instante = fecha.atStartOfDay(zona).toInstant();
        }

        @Override
        public ZoneId getZone() {
            return zona;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instante;
        }
    }
}
