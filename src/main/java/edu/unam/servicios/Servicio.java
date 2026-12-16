package edu.unam.servicios;

import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import edu.unam.modelo.Bibliotecario;
import edu.unam.modelo.Copia;
import edu.unam.modelo.EstadoCopia;
import edu.unam.modelo.EstadoMiembro;
import edu.unam.modelo.FormatoTexto;
import edu.unam.modelo.Libro;
import edu.unam.modelo.Miembro;
import edu.unam.modelo.Multa;
import edu.unam.modelo.Prestamo;
import edu.unam.modelo.Rack;
import edu.unam.modelo.TipoCopia;
import edu.unam.modelo.TipoMiembro;
import edu.unam.modelo.Usuario;
import edu.unam.repositorio.Repositorio;

/**
 * Capa de servicio: concentra la lógica de negocio y las validaciones.
 * La vista solo llama a estos métodos y el repositorio se ocupa de la persistencia.
 */
public class Servicio {

    private final Repositorio repositorio;
    private final Clock clock;

    public Servicio(Repositorio repositorio) {
        this(repositorio, Clock.systemDefaultZone());
    }

    public Servicio(Repositorio repositorio, Clock clock) {
        this.repositorio = repositorio;
        this.clock = clock;
    }

    // ------------------------------------------------------------------
    // Autenticación
    // ------------------------------------------------------------------

    public Miembro autenticar(String id, String clave) {
        String idLimpio = requerido(id, "id");
        String claveLimpia = requerido(clave, "clave");
        Miembro miembro = repositorio.buscar(Miembro.class, idLimpio);
        if (miembro == null || !miembro.getClave().equals(claveLimpia)) {
            throw new IllegalArgumentException("Id o clave incorrectos.");
        }
        return miembro;
    }

    // ------------------------------------------------------------------
    // Libros
    // ------------------------------------------------------------------

    public List<Libro> listarLibros() {
        return repositorio.buscarLista("SELECT l FROM Libro l ORDER BY l.titulo", Libro.class, null);
    }

    public Libro buscarLibro(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return repositorio.buscar(Libro.class, id.trim());
    }

    public List<Libro> buscarLibros(String titulo, String autor, String categoria) {
        String tituloBuscado = normalizar(titulo);
        String autorBuscado = normalizar(autor);
        String categoriaBuscada = normalizar(categoria);
        return repositorio.buscarLista("SELECT l FROM Libro l ORDER BY l.titulo", Libro.class, null)
                .stream()
                .filter(l -> tituloBuscado.isEmpty()
                        || normalizar(l.getTitulo()).contains(tituloBuscado))
                .filter(l -> autorBuscado.isEmpty()
                        || normalizar(l.getAutores()).contains(autorBuscado))
                .filter(l -> categoriaBuscada.isEmpty()
                        || normalizar(l.getCategoria()).contains(categoriaBuscada))
                .toList();
    }

    public List<Libro> buscarLibrosPorTitulo(String titulo) {
        return buscarLibros(titulo, null, null);
    }

    public List<Libro> buscarLibrosPorAutor(String autor) {
        return buscarLibros(null, autor, null);
    }

    public List<Libro> buscarLibrosPorCategoria(String categoria) {
        return buscarLibros(null, null, categoria);
    }

    public Libro agregarLibro(String id, String titulo, String editorial, String autores,
                              String categoria, String isbn, String idioma) {
        String idLimpio = id == null ? "" : id.trim();
        String tituloLimpio = FormatoTexto.formatear(titulo);
        String editorialLimpia = FormatoTexto.formatear(editorial);
        String autoresLimpios = FormatoTexto.formatear(autores);
        String categoriaLimpia = FormatoTexto.formatear(categoria);
        String isbnLimpio = isbn == null ? "" : isbn.trim();
        String idiomaLimpio = FormatoTexto.formatear(idioma);
        Libro.validarDatos(idLimpio, tituloLimpio, editorialLimpia, autoresLimpios,
                categoriaLimpia, isbnLimpio, idiomaLimpio);
        if (repositorio.buscar(Libro.class, idLimpio) != null) {
            throw new IllegalArgumentException("Ya existe un libro con ese id.");
        }
        Libro libro = new Libro(idLimpio, tituloLimpio, editorialLimpia, autoresLimpios,
                categoriaLimpia, isbnLimpio, idiomaLimpio);
        return ejecutarEnTransaccion(() -> {
            repositorio.insertar(libro);
            return libro;
        });
    }

    public void editarLibro(String id, String titulo, String editorial, String autores,
                            String categoria, String isbn, String idioma) {
        String idLimpio = id == null ? "" : id.trim();
        String tituloLimpio = FormatoTexto.formatear(titulo);
        String editorialLimpia = FormatoTexto.formatear(editorial);
        String autoresLimpios = FormatoTexto.formatear(autores);
        String categoriaLimpia = FormatoTexto.formatear(categoria);
        String isbnLimpio = isbn == null ? "" : isbn.trim();
        String idiomaLimpio = FormatoTexto.formatear(idioma);
        Libro.validarDatos(idLimpio, tituloLimpio, editorialLimpia, autoresLimpios,
                categoriaLimpia, isbnLimpio, idiomaLimpio);
        ejecutarEnTransaccion(() -> {
            Libro libro = repositorio.buscar(Libro.class, idLimpio);
            if (libro == null) {
                throw new IllegalArgumentException("No existe el libro indicado.");
            }
            libro.setTitulo(tituloLimpio);
            libro.setEditorial(editorialLimpia);
            libro.setAutores(autoresLimpios);
            libro.setCategoria(categoriaLimpia);
            libro.setIsbn(isbnLimpio);
            libro.setIdioma(idiomaLimpio);
            repositorio.modificar(libro);
        });
    }

    public void eliminarLibro(String id) {
        String idLimpio = requerido(id, "id");
        ejecutarEnTransaccion(() -> {
            Libro libro = repositorio.buscar(Libro.class, idLimpio);
            if (libro == null) {
                throw new IllegalArgumentException("No existe el libro indicado.");
            }
            if (!libro.getCopias().isEmpty()) {
                throw new IllegalArgumentException(
                        "No se puede eliminar el libro porque tiene copias registradas.");
            }
            repositorio.eliminar(libro);
        });
    }

    // ------------------------------------------------------------------
    // Racks
    // ------------------------------------------------------------------

    public List<Rack> listarRacks() {
        return repositorio.buscarLista("SELECT r FROM Rack r ORDER BY r.id", Rack.class, null);
    }

    public Rack agregarRack(String id, String descripcion) {
        String idLimpio = id == null ? "" : id.trim();
        String descripcionLimpia = FormatoTexto.formatear(descripcion);
        Rack.validarDatos(idLimpio, descripcionLimpia);
        if (repositorio.buscar(Rack.class, idLimpio) != null) {
            throw new IllegalArgumentException("Ya existe un rack con ese id.");
        }
        Rack rack = new Rack(idLimpio, descripcionLimpia);
        return ejecutarEnTransaccion(() -> {
            repositorio.insertar(rack);
            return rack;
        });
    }

    public void editarRack(String id, String descripcion) {
        String idLimpio = id == null ? "" : id.trim();
        String descripcionLimpia = FormatoTexto.formatear(descripcion);
        Rack.validarDatos(idLimpio, descripcionLimpia);
        ejecutarEnTransaccion(() -> {
            Rack rack = repositorio.buscar(Rack.class, idLimpio);
            if (rack == null) {
                throw new IllegalArgumentException("No existe el rack indicado.");
            }
            rack.setDescripcion(descripcionLimpia);
            repositorio.modificar(rack);
        });
    }

    public void eliminarRack(String id) {
        String idLimpio = requerido(id, "id");
        ejecutarEnTransaccion(() -> {
            Rack rack = repositorio.buscar(Rack.class, idLimpio);
            if (rack == null) {
                throw new IllegalArgumentException("No existe el rack indicado.");
            }
            List<Copia> copias = repositorio.buscarLista(
                    "SELECT c FROM Copia c WHERE c.rack.id = :id", Copia.class, Map.of("id", idLimpio));
            if (!copias.isEmpty()) {
                throw new IllegalArgumentException(
                        "No se puede eliminar el rack porque tiene copias asociadas.");
            }
            repositorio.eliminar(rack);
        });
    }

    // ------------------------------------------------------------------
    // Copias
    // ------------------------------------------------------------------

    public List<Copia> listarCopias() {
        return repositorio.buscarLista("SELECT c FROM Copia c ORDER BY c.id", Copia.class, null);
    }

    public List<Copia> listarCopiasDisponiblesParaPrestamo() {
        return listarCopias().stream().filter(Copia::puedePrestarse).toList();
    }

    public Copia buscarCopia(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return repositorio.buscar(Copia.class, id.trim());
    }

    public Copia agregarCopia(String id, String idLibro, String idRack,
                              double precio, TipoCopia tipo) {
        String idLimpio = id == null ? "" : id.trim();
        if (idLimpio.isEmpty()) {
            throw new IllegalArgumentException("El campo id es obligatorio.");
        }
        if (repositorio.buscar(Copia.class, idLimpio) != null) {
            throw new IllegalArgumentException("Ya existe una copia con ese id.");
        }
        Libro libro = repositorio.buscar(Libro.class, requerido(idLibro, "id del libro"));
        if (libro == null) {
            throw new IllegalArgumentException("No existe el libro indicado.");
        }
        Rack rack = repositorio.buscar(Rack.class, requerido(idRack, "id del rack"));
        if (rack == null) {
            throw new IllegalArgumentException("No existe el rack indicado.");
        }
        Copia.validarDatos(idLimpio, libro, rack, precio, tipo, EstadoCopia.DISPONIBLE);
        Copia copia = new Copia(idLimpio, libro, rack, precio, tipo);
        return ejecutarEnTransaccion(() -> {
            libro.agregarCopia(copia);
            repositorio.insertar(copia);
            return copia;
        });
    }

    public void editarCopia(String id, String idLibro, String idRack,
                            double precio, TipoCopia tipo, EstadoCopia estado) {
        String idLimpio = id == null ? "" : id.trim();
        Copia.validarEstadoEditable(estado);
        ejecutarEnTransaccion(() -> {
            Copia copia = repositorio.buscar(Copia.class, idLimpio);
            if (copia == null) {
                throw new IllegalArgumentException("No existe la copia indicada.");
            }
            if (buscarPrestamoActivoDeCopiaInterno(idLimpio) != null) {
                throw new IllegalArgumentException(
                        "No se puede modificar una copia que tiene un préstamo activo. "
                        + "Registre la devolución primero.");
            }
            Libro libro = repositorio.buscar(Libro.class, requerido(idLibro, "id del libro"));
            if (libro == null) {
                throw new IllegalArgumentException("No existe el libro indicado.");
            }
            Rack rack = repositorio.buscar(Rack.class, requerido(idRack, "id del rack"));
            if (rack == null) {
                throw new IllegalArgumentException("No existe el rack indicado.");
            }
            Copia.validarDatos(idLimpio, libro, rack, precio, tipo, estado);
            Libro libroAnterior = copia.getLibro();
            if (libroAnterior != null && !libroAnterior.getId().equals(libro.getId())) {
                libroAnterior.quitarCopia(copia);
                libro.agregarCopia(copia);
            }
            copia.setLibro(libro);
            copia.setRack(rack);
            copia.setPrecio(precio);
            copia.setTipo(tipo);
            copia.setEstado(estado);
            repositorio.modificar(copia);
        });
    }

    public void eliminarCopia(String id) {
        String idLimpio = requerido(id, "id");
        ejecutarEnTransaccion(() -> {
            Copia copia = repositorio.buscar(Copia.class, idLimpio);
            if (copia == null) {
                throw new IllegalArgumentException("No existe la copia indicada.");
            }
            if (buscarPrestamoActivoDeCopiaInterno(idLimpio) != null) {
                throw new IllegalArgumentException(
                        "No se puede eliminar una copia que tiene un préstamo activo.");
            }
            List<Prestamo> prestamos = repositorio.buscarLista(
                    "SELECT p FROM Prestamo p WHERE p.copia.id = :id", Prestamo.class,
                    Map.of("id", idLimpio));
            if (!prestamos.isEmpty()) {
                throw new IllegalArgumentException(
                        "No se puede eliminar la copia porque tiene préstamos registrados. "
                        + "Puede marcarla como perdida.");
            }
            List<Multa> multas = repositorio.buscarLista(
                    "SELECT m FROM Multa m WHERE m.copia.id = :id", Multa.class,
                    Map.of("id", idLimpio));
            if (!multas.isEmpty()) {
                throw new IllegalArgumentException(
                        "No se puede eliminar la copia porque tiene multas registradas.");
            }
            if (copia.getLibro() != null) {
                copia.getLibro().quitarCopia(copia);
            }
            repositorio.eliminar(copia);
        });
    }

    // ------------------------------------------------------------------
    // Miembros (usuarios y bibliotecarios)
    // ------------------------------------------------------------------

    public List<Miembro> listarMiembros() {
        return repositorio.buscarLista(
                "SELECT m FROM Miembro m ORDER BY m.apellido, m.nombre", Miembro.class, null);
    }

    public List<Usuario> listarUsuarios() {
        return repositorio.buscarLista(
                "SELECT u FROM Usuario u ORDER BY u.apellido, u.nombre", Usuario.class, null);
    }

    public Miembro buscarMiembro(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return repositorio.buscar(Miembro.class, id.trim());
    }

    public Miembro agregarMiembro(String id, String clave, String nombre, String apellido,
                                  TipoMiembro tipo, EstadoMiembro estado) {
        String idLimpio = id == null ? "" : id.trim();
        String claveLimpia = clave == null ? "" : clave.trim();
        String nombreLimpio = FormatoTexto.formatear(nombre);
        String apellidoLimpio = FormatoTexto.formatear(apellido);
        Miembro.validarDatos(idLimpio, claveLimpia, nombreLimpio, apellidoLimpio);
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de miembro es obligatorio.");
        }
        if (repositorio.buscar(Miembro.class, idLimpio) != null) {
            throw new IllegalArgumentException("Ya existe un miembro con ese id.");
        }
        EstadoMiembro estadoFinal = estado == null ? EstadoMiembro.ALTA : estado;
        Miembro miembro;
        if (tipo == TipoMiembro.BIBLIOTECARIO) {
            miembro = new Bibliotecario(idLimpio, claveLimpia, nombreLimpio, apellidoLimpio, estadoFinal);
        } else {
            miembro = new Usuario(idLimpio, claveLimpia, nombreLimpio, apellidoLimpio, estadoFinal);
        }
        return ejecutarEnTransaccion(() -> {
            repositorio.insertar(miembro);
            return miembro;
        });
    }

    public void editarMiembro(String id, String clave, String nombre, String apellido,
                              EstadoMiembro estado) {
        String idLimpio = id == null ? "" : id.trim();
        String claveLimpia = clave == null ? "" : clave.trim();
        String nombreLimpio = FormatoTexto.formatear(nombre);
        String apellidoLimpio = FormatoTexto.formatear(apellido);
        Miembro.validarDatos(idLimpio, claveLimpia, nombreLimpio, apellidoLimpio);
        Miembro.validarEstado(estado);
        ejecutarEnTransaccion(() -> {
            Miembro miembro = repositorio.buscar(Miembro.class, idLimpio);
            if (miembro == null) {
                throw new IllegalArgumentException("No existe el miembro indicado.");
            }
            miembro.setClave(claveLimpia);
            miembro.setNombre(nombreLimpio);
            miembro.setApellido(apellidoLimpio);
            miembro.setEstado(estado);
            repositorio.modificar(miembro);
        });
    }

    public void eliminarMiembro(String id) {
        String idLimpio = requerido(id, "id");
        ejecutarEnTransaccion(() -> {
            Miembro miembro = repositorio.buscar(Miembro.class, idLimpio);
            if (miembro == null) {
                throw new IllegalArgumentException("No existe el miembro indicado.");
            }
            List<Prestamo> prestamos = repositorio.buscarLista(
                    "SELECT p FROM Prestamo p WHERE p.usuario.id = :id", Prestamo.class,
                    Map.of("id", idLimpio));
            if (!prestamos.isEmpty()) {
                throw new IllegalArgumentException(
                        "No se puede eliminar el miembro porque tiene préstamos registrados. "
                        + "Puede darlo de baja.");
            }
            List<Multa> multas = repositorio.buscarLista(
                    "SELECT m FROM Multa m WHERE m.usuario.id = :id", Multa.class,
                    Map.of("id", idLimpio));
            if (!multas.isEmpty()) {
                throw new IllegalArgumentException(
                        "No se puede eliminar el miembro porque tiene multas registradas. "
                        + "Puede darlo de baja.");
            }
            repositorio.eliminar(miembro);
        });
    }

    // ------------------------------------------------------------------
    // Préstamos y devoluciones
    // ------------------------------------------------------------------

    /**
     * Registra el préstamo de una copia a un usuario aplicando todas las reglas:
     * miembro activo, sin préstamos vencidos, límite de 5, copia disponible y
     * no de referencia, vencimiento a 10 días.
     */
    public Prestamo tomarCopia(String idCopia, String idUsuario) {
        String copiaLimpia = requerido(idCopia, "id de la copia");
        String usuarioLimpio = requerido(idUsuario, "id del usuario");
        return ejecutarEnTransaccion(() -> {
            Miembro miembro = repositorio.buscar(Miembro.class, usuarioLimpio);
            if (miembro == null) {
                throw new IllegalArgumentException("No existe el miembro indicado.");
            }
            if (!(miembro instanceof Usuario usuario)) {
                throw new IllegalArgumentException("Solo los usuarios pueden solicitar préstamos.");
            }
            if (!usuario.estaActivo()) {
                throw new IllegalArgumentException(
                        "El miembro está dado de baja y no puede solicitar préstamos.");
            }
            LocalDate hoy = LocalDate.now(clock);
            List<Prestamo> activos = listarPrestamosActivosDeUsuarioInterno(usuario.getId());
            for (Prestamo prestamo : activos) {
                if (prestamo.estaVencido(hoy)) {
                    throw new IllegalArgumentException(
                            "El miembro tiene préstamos vencidos sin devolver.");
                }
            }
            if (activos.size() >= Usuario.MAXIMO_PRESTAMOS) {
                throw new IllegalArgumentException(
                        "El miembro alcanzó el límite máximo de " + Usuario.MAXIMO_PRESTAMOS
                        + " préstamos simultáneos.");
            }
            Copia copia = repositorio.buscar(Copia.class, copiaLimpia);
            if (copia == null) {
                throw new IllegalArgumentException("No existe la copia indicada.");
            }
            if (!copia.estaDisponible()) {
                throw new IllegalArgumentException("La copia no está disponible para préstamo.");
            }
            if (copia.esDeReferencia()) {
                throw new IllegalArgumentException("Las copias de referencia no se pueden prestar.");
            }
            LocalDate vencimiento = hoy.plusDays(usuario.getMaximoDiasPrestamo());
            Prestamo.validarDatos(usuario, copia, hoy, vencimiento);
            Prestamo prestamo = new Prestamo(usuario, copia, hoy, vencimiento);
            copia.setEstado(EstadoCopia.PRESTADA);
            repositorio.insertar(prestamo);
            repositorio.modificar(copia);
            return prestamo;
        });
    }

    /**
     * Registra la devolución de una copia prestada a un usuario. Si la devolución
     * es posterior al vencimiento genera una multa (días de retraso por precio
     * estimado de la copia) y la persiste. Devuelve la multa generada o null.
     */
    public Multa devolverCopia(String idCopia, String idUsuario) {
        String copiaLimpia = requerido(idCopia, "id de la copia");
        String usuarioLimpio = requerido(idUsuario, "id del usuario");
        return ejecutarEnTransaccion(() -> {
            Miembro miembro = repositorio.buscar(Miembro.class, usuarioLimpio);
            if (miembro == null) {
                throw new IllegalArgumentException("No existe el miembro indicado.");
            }
            if (!(miembro instanceof Usuario usuario)) {
                throw new IllegalArgumentException("Solo los usuarios pueden registrar devoluciones.");
            }
            Copia copia = repositorio.buscar(Copia.class, copiaLimpia);
            if (copia == null) {
                throw new IllegalArgumentException("No existe la copia indicada.");
            }
            Prestamo prestamo = buscarPrestamoActivoDeCopiaInterno(copiaLimpia);
            if (prestamo == null) {
                throw new IllegalArgumentException("La copia no tiene un préstamo activo.");
            }
            if (!prestamo.getUsuario().getId().equals(usuario.getId())) {
                throw new IllegalArgumentException("La copia está prestada a otro miembro.");
            }
            LocalDate hoy = LocalDate.now(clock);
            prestamo.setFechaDevolucion(hoy);
            copia.setEstado(EstadoCopia.DISPONIBLE);
            Multa multa = null;
            long dias = prestamo.diasRetraso(hoy);
            if (dias > 0) {
                double monto = prestamo.calcularMulta(hoy);
                multa = new Multa(usuario, copia, (int) dias, monto, hoy);
                repositorio.insertar(multa);
            }
            repositorio.modificar(prestamo);
            repositorio.modificar(copia);
            return multa;
        });
    }

    public Prestamo buscarPrestamoActivoDeCopia(String idCopia) {
        if (idCopia == null || idCopia.trim().isEmpty()) {
            return null;
        }
        return buscarPrestamoActivoDeCopiaInterno(idCopia.trim());
    }

    private Prestamo buscarPrestamoActivoDeCopiaInterno(String idCopia) {
        List<Prestamo> activos = repositorio.buscarLista(
                "SELECT p FROM Prestamo p WHERE p.copia.id = :id AND p.fechaDevolucion IS NULL "
                + "ORDER BY p.id DESC",
                Prestamo.class, Map.of("id", idCopia));
        return activos.isEmpty() ? null : activos.get(0);
    }

    public List<Prestamo> listarPrestamosActivos() {
        return repositorio.buscarLista(
                "SELECT p FROM Prestamo p WHERE p.fechaDevolucion IS NULL "
                + "ORDER BY p.fechaVencimiento, p.id",
                Prestamo.class, null);
    }

    public List<Prestamo> listarPrestamosActivosDeUsuario(String idUsuario) {
        if (idUsuario == null || idUsuario.trim().isEmpty()) {
            return List.of();
        }
        return listarPrestamosActivosDeUsuarioInterno(idUsuario.trim());
    }

    private List<Prestamo> listarPrestamosActivosDeUsuarioInterno(String idUsuario) {
        return repositorio.buscarLista(
                "SELECT p FROM Prestamo p WHERE p.usuario.id = :id AND p.fechaDevolucion IS NULL "
                + "ORDER BY p.fechaVencimiento, p.id",
                Prestamo.class, Map.of("id", idUsuario));
    }

    public List<Prestamo> listarPrestamosDeUsuario(String idUsuario) {
        if (idUsuario == null || idUsuario.trim().isEmpty()) {
            return List.of();
        }
        return repositorio.buscarLista(
                "SELECT p FROM Prestamo p WHERE p.usuario.id = :id "
                + "ORDER BY p.fechaPrestamo DESC, p.id DESC",
                Prestamo.class, Map.of("id", idUsuario.trim()));
    }

    public List<Prestamo> listarPrestamosDeLibro(String idLibro) {
        if (idLibro == null || idLibro.trim().isEmpty()) {
            return List.of();
        }
        return repositorio.buscarLista(
                "SELECT p FROM Prestamo p WHERE p.copia.libro.id = :id "
                + "ORDER BY p.fechaPrestamo DESC, p.id DESC",
                Prestamo.class, Map.of("id", idLibro.trim()));
    }

    public List<Prestamo> listarPrestamosDeCopia(String idCopia) {
        if (idCopia == null || idCopia.trim().isEmpty()) {
            return List.of();
        }
        return repositorio.buscarLista(
                "SELECT p FROM Prestamo p WHERE p.copia.id = :id "
                + "ORDER BY p.fechaPrestamo DESC, p.id DESC",
                Prestamo.class, Map.of("id", idCopia.trim()));
    }

    public List<Prestamo> listarTodosPrestamos() {
        return repositorio.buscarLista(
                "SELECT p FROM Prestamo p ORDER BY p.fechaPrestamo DESC, p.id DESC",
                Prestamo.class, null);
    }

    // ------------------------------------------------------------------
    // Multas (solo consulta; su gestión pertenece a otro sistema)
    // ------------------------------------------------------------------

    public List<Multa> listarMultas() {
        return repositorio.buscarLista(
                "SELECT m FROM Multa m ORDER BY m.fechaGeneracion DESC, m.id DESC",
                Multa.class, null);
    }

    public List<Multa> listarMultasDeUsuario(String idUsuario) {
        if (idUsuario == null || idUsuario.trim().isEmpty()) {
            return List.of();
        }
        return repositorio.buscarLista(
                "SELECT m FROM Multa m WHERE m.usuario.id = :id "
                + "ORDER BY m.fechaGeneracion DESC, m.id DESC",
                Multa.class, Map.of("id", idUsuario.trim()));
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private <T> T ejecutarEnTransaccion(Supplier<T> accion) {
        repositorio.iniciarTransaccion();
        try {
            T resultado = accion.get();
            repositorio.confirmarTransaccion();
            return resultado;
        } catch (RuntimeException e) {
            repositorio.descartarTransaccion();
            throw e;
        }
    }

    private void ejecutarEnTransaccion(Runnable accion) {
        ejecutarEnTransaccion(() -> {
            accion.run();
            return null;
        });
    }

    private static String requerido(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    /**
     * Pasa el texto a minúsculas y quita acentos para que la búsqueda sea
     * insensible a mayúsculas y tildes (por ejemplo, "García" y "garcia").
     */
    private static String normalizar(String valor) {
        if (valor == null) {
            return "";
        }
        String minusculas = valor.trim().toLowerCase();
        return Normalizer.normalize(minusculas, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
}
