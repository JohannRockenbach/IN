# Diagrama de clases del modelo — Sistema de Biblioteca

El diagrama editable para **draw.io / diagrams.net** es `diagrama-clases.drawio`
(estilo UML simple: cajas blancas, bordes oscuros y conectores ortogonales).
La vista previa es `diagrama-clases.png` y también hay copias en la carpeta
superior como `Diagrama de Clases - Biblioteca.drawio` y
`Diagrama de Clases - Biblioteca.png`.

Para editarlo: abrir [app.diagrams.net](https://app.diagrams.net) o la app de
draw.io → **Abrir** → seleccionar `diagrama-clases.drawio`.

## Criterios del modelo

- El diagrama refleja las entidades JPA implementadas en `edu.unam.modelo`.
- La búsqueda queda centralizada en `Servicio` con métodos diferenciados por
  nombre (`buscarLibrosPorTitulo`, `buscarLibrosPorAutor`,
  `buscarLibrosPorCategoria` y `buscarLibros(titulo, autor, categoria)`), ya que
  en Java no es posible sobrecargar un método solo cambiando el nombre del
  parámetro.
- Los identificadores de negocio son `String` (miembro, libro, copia, rack); los
  ids de `Prestamo` y `Multa` son `Long` autogenerados.
- `Prestamo` es la única fuente de fecha de préstamo, vencimiento, devolución y
  titular de la copia; se quitaron esos datos duplicados de `Copia`.
- `TipoCopia` incluye `REFERENCIA`, que no puede prestarse.
- Las operaciones de gestión (ABMs, préstamos, devoluciones, búsqueda) viven en
  `Servicio`; las entidades conservan reglas de dominio propias (`estaActivo`,
  `puedePrestarse`, `estaVencido`, `diasRetraso`, `calcularMulta`).

## Relaciones principales

- `Miembro` (abstracta) ← `Usuario`, `Bibliotecario`.
- `Libro` 1 — 0..* `Copia`; `Rack` 1 — 0..* `Copia`.
- `Usuario` 1 — 0..* `Prestamo`; `Copia` 1 — 0..* `Prestamo`.
- `Prestamo` ..> `Multa` (la genera si hay retraso); `Usuario` y `Copia` se
  asocian a sus multas.
- Enums: `EstadoMiembro`, `TipoMiembro`, `TipoCopia`, `EstadoCopia`.

## Capas (acercamiento MVC)

```text
Vista (JavaFX)  →  Servicio (lógica y validaciones)  →  Repositorio (JPA/Hibernate)  →  Modelo (entidades)
edu.unam.vistas     edu.unam.servicios                   edu.unam.repositorio            edu.unam.modelo
```
