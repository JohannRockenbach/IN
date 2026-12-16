# Sistema de Gestión de Biblioteca — Integrador POO I

Trabajo integrador de **Programación Orientada a Objetos I** (UNaM): sistema de
gestión de biblioteca con ingreso por id/clave, catálogo de libros y copias,
racks, préstamos con límites, devoluciones con generación de multas, ABMs y
persistencia en base de datos mediante ORM.

## Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 17+ (probado con JDK 22) |
| Interfaz gráfica | JavaFX 21 |
| Persistencia | JPA + Hibernate 6.5 |
| Base de datos | SQLite |
| Build | Maven 3.8+ |
| Pruebas | JUnit 5 |

## Cómo ejecutar

Desde la carpeta `BibliotecaIntegrador`:

```bash
mvn clean javafx:run
```

La primera ejecución descarga las dependencias de Maven. La base `biblioteca.db`
se crea automáticamente en la carpeta del proyecto y, si está vacía, se cargan
datos de demostración (ver credenciales abajo). Para reiniciar desde cero, borrar
`biblioteca.db` y volver a ejecutar.

Pruebas automatizadas (31 tests de reglas de negocio, modelo, formato y persistencia):

```bash
mvn test
```

## Credenciales de demostración

| Rol | Id | Clave | Estado |
|---|---|---|---|
| Bibliotecario | `admin` | `admin123` | Alta |
| Usuario | `12345678` | `usuario123` | Alta |
| Usuario | `87654321` | `baja123` | Baja (no puede sacar copias) |

Datos iniciales: 2 racks, 3 libros, 6 copias (incluye una copia de
`REFERENCIA` no prestable, una de `TAPA_DURA`, una `RUSTICA`, una `AUDIOLIBRO`
y una `ELECTRONICO`).

## Pantallas

- **Ingreso**: valida id y clave de usuarios y bibliotecarios.
- **Buscar libros** (todos los roles): búsqueda por título, autor o categoría
  temática (insensible a mayúsculas y tildes), con detalle de copias, rack, tipo,
  estado, precio estimado y si es prestable. La columna "Disponibles" cuenta solo
  copias prestables (excluye las de referencia). Un usuario puede sacar una copia.
- **Mis préstamos** (usuario): préstamos activos e historial; devolución con
  cálculo automático de multa si corresponde.
- **Mis multas** (usuario): consulta de sus multas.
- **Libros, Copias, Racks, Miembros** (bibliotecario): ABMs con validaciones.
- **Préstamos** (bibliotecario): registra préstamos, devoluciones y consulta el
  historial por usuario, por libro, por copia o completo.
- **Multas** (bibliotecario): consulta de todas las multas generadas.

## Validaciones implementadas

Las validaciones de campos (`validarDatos`) están en las clases del modelo y el
formato global de escritura normaliza espacios, mayúsculas y conectores antes de
guardar (por ejemplo `mariBeL` → `Maribel`, `cien AÑOS de soledad` →
`Cien Años de Soledad`). Las reglas que requieren consultar datos (unicidad,
límites, préstamos vencidos) se coordinan desde `Servicio`.

- **Ingreso**: id y clave obligatorios; se valida existencia del miembro y
  coincidencia de clave. Roles usuario y bibliotecario.
- **Búsqueda**: por título, autor(es) y categoría temática, combinables,
  insensible a mayúsculas/tildes.
- **Libros**: id único; título, editorial, autor(es), categoría, ISBN e
  idioma obligatorios. No se elimina un libro con copias registradas.
- **Copias**: id único; libro y rack existentes; precio
  estimado mayor a cero; tipo obligatorio. Estados `DISPONIBLE`, `PRESTADA`,
  `PERDIDA`; `PRESTADA` solo se asigna al prestar. Una copia con préstamo activo
  no se edita ni elimina; con historial no se elimina. Las copias `REFERENCIA`
  no se prestan. Rack con id único, descripción obligatoria y no se elimina si
  tiene copias.
- **Préstamos**:
  - Solo usuarios (no bibliotecarios) y solo si están en estado `ALTA`.
  - Sin préstamos activos vencidos (`vencimiento < hoy`).
  - Máximo 5 préstamos activos simultáneos.
  - Copia `DISPONIBLE`, no `PERDIDA` y no `REFERENCIA`.
  - Vencimiento a 10 días desde la fecha del préstamo.
  - Información consultable: préstamos activos, historial por usuario, por libro
    (todas sus copias), por copia o completo, y titular de una copia.
- **Devolución y multas**: valida que exista préstamo activo de la copia y
  que el usuario sea su titular. Si se devuelve después del vencimiento genera
  multa = `días de retraso × precio estimado de la copia`. Las multas solo se
  generan y consultan; su gestión (pago, etc.) corresponde a otro sistema.
- **Miembros**: id único; clave, nombre y apellido obligatorios; estado
  `ALTA`/`BAJA`. No se elimina un miembro con préstamos o multas registradas (se
  sugiere darlo de baja); no se elimina el miembro conectado.

## Persistencia

Configurada en `src/main/resources/META-INF/persistence.xml` con la unidad
`BibliotecaPU`:

- URL por defecto: `jdbc:sqlite:biblioteca.db`.
- Dialecto: `org.hibernate.community.dialect.SQLiteDialect`.
- Esquema: `hibernate.hbm2ddl.auto=update` (crea/actualiza tablas al iniciar).

SQLite está permitida explícitamente por la consigna ("PostgreSQL, MariaDB,
MySQL o SQLite utilizando un ORM"). El acceso a datos queda encapsulado en
`edu.unam.repositorio.Repositorio` mediante JPA, por lo que el ORM es
Hibernate y el modelo usa anotaciones `jakarta.persistence`.

## Estructura del proyecto (acercamiento MVC)

```text
src/main/java/edu/unam/
├── App.java                      # arranque JavaFX y armado de capas
├── modelo/                       # entidades JPA y enums del dominio
│   ├── Miembro, Usuario, Bibliotecario
│   ├── Libro, Copia, Rack
│   ├── Prestamo, Multa
│   └── EstadoMiembro, TipoMiembro, TipoCopia, EstadoCopia
├── repositorio/
│   └── Repositorio.java          # persistencia genérica con EntityManager
├── servicios/
│   ├── Servicio.java             # lógica de negocio y validaciones
│   └── DatosIniciales.java       # datos de demostración
└── vistas/                       # pantallas JavaFX
    ├── Vista.java, VistaLogin.java, VistaPrincipal.java
    ├── VistaBusquedaLibros.java, VistaMisPrestamos.java, VistaPrestamos.java
    ├── VistaMultas.java
    └── VistaLibros.java, VistaCopias.java, VistaRacks.java, VistaMiembros.java
src/test/java/edu/unam/servicios/ServicioTest.java   # 20 tests JUnit 5
src/test/java/edu/unam/servicios/BibliotecaRegresionTest.java # 4 tests de regresión
src/test/java/edu/unam/modelo/FormatoTextoTest.java # 3 tests de formato
src/test/java/edu/unam/modelo/ValidacionesModeloTest.java # 4 tests de validaciones del modelo
docs/diagrama-clases.md, docs/diagrama-clases.drawio, docs/diagrama-clases.png
```

Flujo de capas:

```text
Vista (JavaFX) → Servicio (validaciones) → Repositorio (JPA) → Modelo (entidades) → SQLite
```

## Diagrama de clases

![Diagrama de clases del sistema Biblioteca](docs/diagrama-clases.png)

- `docs/diagrama-clases.drawio`: diagrama editable en draw.io / diagrams.net.
- `docs/diagrama-clases.png`: vista previa exportada.
- `docs/diagrama-clases.md`: notas de diseño y criterios del modelo.
- `docs/documentacion-tecnica.pdf`: documentación técnica completa del proyecto.
- Copias en la carpeta superior: `../Diagrama de Clases - Biblioteca.drawio`,
  `../Diagrama de Clases - Biblioteca.png` y
  `../Documentación Completa y Mejorada del Proyecto - Biblioteca.pdf`.

El diagrama final unifica el tipo de los ids (`String` para ids de negocio),
centraliza la búsqueda en el servicio, evita datos duplicados entre `Copia` y
`Prestamo`, incluye `REFERENCIA` como tipo de copia y separa las operaciones de
gestión en la capa de servicio.

## Notas de diseño

- `Prestamo` es la fuente única de fechas, titular y vencimiento; `Copia` solo
  mantiene su estado operativo.
- Las reglas de dominio viven en las entidades (`estaActivo`, `estaVencido`,
  `diasRetraso`, `calcularMulta`, `puedePrestarse`) y se aplican desde `Servicio`.
- Se puede inyectar un `Clock` en `Servicio` para pruebas deterministas de
  vencimientos y multas.
- La gestión de pagos de multas no se implementa por indicación de la consigna.
