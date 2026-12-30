# Diagrama de clases del dominio final

```mermaid
classDiagram
  Gasto "*" --> "1" Categoria
  FiltroGastos ..> Gasto : filtra
  FiltroGastos --> "*" Categoria
  CuentaCompartida "1" *-- "2..*" Participante
  CuentaCompartida "1" o-- "*" Gasto
  Gasto "*" --> "0..1" Participante : pagado por
  Alerta "*" --> "0..1" Categoria
  Alerta --> "1" EstrategiaPeriodo
  EstrategiaPeriodo <|.. PeriodoSemanal
  EstrategiaPeriodo <|.. PeriodoMensual
  Notificacion "*" --> "1" Alerta

  class Gasto {
    -String id
    -double cantidad
    -LocalDate fecha
    -Categoria categoria
    +actualizar(cantidad, fecha, categoria)
  }

  class Categoria {
    +List~Categoria~ PREDEFINIDAS
    -String nombre
    +esPredefinida() boolean
  }

  class FiltroGastos {
    -Set~Month~ meses
    -LocalDate fechaDesde
    -LocalDate fechaHasta
    -Set~Categoria~ categorias
    +porMes(mes)
    +porMeses(meses)
    +desde(fecha)
    +hasta(fecha)
    +porCategoria(cat)
    +porCategorias(cats)
    +aPredicado() Predicate~Gasto~
    +aplicar(gastos) List~Gasto~
  }

  class CuentaCompartida {
    -String id
    -String nombre
  }

  class Participante {
    -String nombre
    -double porcentaje
    -double saldo
  }

  class Alerta {
    -String id
    -double limite
    -EstrategiaPeriodo periodo
    -Categoria categoria
    +superada(gastos, fecha) boolean
  }

  class EstrategiaPeriodo {
    <<interface>>
    +inicio(fecha) LocalDate
    +fin(fecha) LocalDate
  }

  class PeriodoSemanal {
    +inicio(fecha) LocalDate
    +fin(fecha) LocalDate
  }

  class PeriodoMensual {
    +inicio(fecha) LocalDate
    +fin(fecha) LocalDate
  }

  class Notificacion {
    -Alerta alerta
    -LocalDate inicioPeriodo
    -String mensaje
    -boolean leida
    +marcarLeida()
  }
```

## Resumen del dominio

### Conceptos principales

- **`Gasto` y `Categoria`**: representan la unidad básica de registro económico y su clasificación. Un gasto pertenece siempre a una categoría y puede asociarse opcionalmente a un `Participante` cuando se imputa dentro de una `CuentaCompartida`.
- **`FiltroGastos`**: encapsula los criterios de consulta sobre colecciones de gastos (meses, rango de fechas y categorías), exponiendo tanto un predicado reutilizable (`aPredicado()`) como el filtrado directo (`aplicar(gastos)`).
- **`Alerta`, `EstrategiaPeriodo` y `Notificacion`**: modelan los límites de gasto periódicos (patrón *Strategy* para calcular los límites semanal y mensual mediante `PeriodoSemanal` y `PeriodoMensual`) y el registro de avisos generados al superarlos.
- **`CuentaCompartida` y `Participante`**: agrupan gastos compartidos entre dos o más personas, registrando quién pagó cada gasto y manteniendo el porcentaje de reparto y el saldo resultante de cada participante.

### Reglas de negocio clave

- **Invariantes de `Gasto`**:
  - Cada gasto mantiene un identificador `id` único e inmutable tras su creación.
  - `cantidad` debe ser un valor numérico válido y estrictamente positivo (`> 0`).
  - `fecha` y `categoria` son obligatorias (no nulas).
  - `actualizar(cantidad, fecha, categoria)` modifica únicamente los datos editables conservando el mismo `id` y aplicando las mismas validaciones que en la creación.
- **Categorías predefinidas vs personalizadas**:
  - Las categorías base se exponen en `Categoria.PREDEFINIDAS` y se distinguen de las creadas por el usuario mediante `esPredefinida()`.
  - Las categorías predefinidas no pueden renombrarse ni eliminarse.
  - Las categorías personalizadas sí pueden gestionarse por el usuario, impidiendo nombres vacíos o duplicados y protegiendo la integridad referencial frente a gastos o alertas que las referencien.
- **Composición de filtros (`FiltroGastos`)**:
  - Los métodos de configuración (`porMes`, `porMeses`, `desde`, `hasta`, `porCategoria`, `porCategorias`) permiten componer criterios de forma incremental.
  - Dentro de un mismo criterio de selección múltiple (meses o categorías) se aplica una unión lógica (**OR**); entre criterios distintos (meses, rango de fechas y categorías) se aplica una intersección lógica (**AND**).
  - Si un criterio no está definido o está vacío, no restringe el resultado. En el rango de fechas, `fechaDesde` y `fechaHasta` son límites inclusivos (y si ambos se indican, `fechaDesde <= fechaHasta`).
- **Separación de responsabilidades entre módulos**:
  - **Persona 1 (Core, Filtros, Vista principal y CLI)**: entidades `Gasto`, `Categoria` y `FiltroGastos`, persistencia compartida en SQLite, tabla principal con resumen/total e interfaz de línea de comandos.
  - **Persona 2 (Visualización, Calendario, Alertas y Notificaciones)**: gráficos de barras y circulares, vista de calendario con CalendarFX, evaluación de `Alerta` mediante `EstrategiaPeriodo` (`PeriodoSemanal` y `PeriodoMensual`) y gestión de `Notificacion`.
  - **Persona 3 (Cuentas compartidas e Importación bancaria)**: gestión de `CuentaCompartida` y `Participante` (reparto equitativo o por porcentajes que sumen 100 %, miembros bloqueados tras la creación y cálculo de saldos) e importación de ficheros bancarios.
