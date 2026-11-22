# Propuesta de arquitectura para Constancias

## Alcance y supuestos confirmados

- Monolito modular con Spring Boot, Maven y Java 25. PostgreSQL en Supabase y H2 para las pruebas. Paquete base `com.constancias`.
- Tres módulos: `alumnos`, `constancias` y `notificaciones`. Solo sus contratos públicos (`api`) cruzan los límites de un módulo.
- Un alumno puede tener varias inscripciones, una por periodo. Cada inscripción pertenece exactamente a un alumno y a un periodo.
- Solo puede haber un periodo vigente a la vez.
- Solo se emite una constancia si el alumno tiene una inscripción activa en el periodo vigente.
- Cada constancia lleva un folio único.
- El aviso al alumno de que su constancia está lista se simula escribiendo en el log. El módulo de notificaciones puede guardar un registro de despacho para evitar avisos duplicados.
- No crear ni modificar código todavía.

## Esquema relacional propuesto

Se usa UUID como clave primaria, `timestamptz` para los instantes y `snake_case` para los nombres de las tablas.

### Módulo `alumnos`

- `alumnos`
  - `id UUID PRIMARY KEY`
  - `matricula VARCHAR NOT NULL UNIQUE`
  - `nombre_completo VARCHAR NOT NULL`
  - `correo VARCHAR NOT NULL UNIQUE`
  - `carrera VARCHAR NOT NULL`
  - `activo BOOLEAN NOT NULL`
  - `created_at TIMESTAMPTZ NOT NULL`
- `periodos`
  - `id UUID PRIMARY KEY`
  - `clave VARCHAR NOT NULL UNIQUE`, por ejemplo `2026-2`.
  - `fecha_inicio DATE NOT NULL`
  - `fecha_fin DATE NOT NULL`
  - `vigente BOOLEAN NOT NULL`
  - `CHECK (fecha_fin > fecha_inicio)`.
  - En PostgreSQL, un índice único parcial sobre `vigente` `WHERE vigente = true` impide tener dos periodos vigentes.
- `inscripciones`
  - `id UUID PRIMARY KEY`
  - `alumno_id UUID NOT NULL REFERENCES alumnos(id)`
  - `periodo_id UUID NOT NULL REFERENCES periodos(id)`
  - `semestre SMALLINT NOT NULL`
  - `estatus VARCHAR NOT NULL`: por ejemplo `ACTIVA` o `BAJA`.
  - `created_at TIMESTAMPTZ NOT NULL`
  - `UNIQUE (alumno_id, periodo_id)` e índice por `periodo_id`.

### Módulo `constancias`

- `constancias`
  - `id UUID PRIMARY KEY`
  - `folio VARCHAR NOT NULL UNIQUE`
  - `alumno_id UUID NOT NULL`: identificador externo del módulo `alumnos`. Se valida por su API pública y no hay FK entre módulos.
  - `inscripcion_id UUID NOT NULL`: referencia lógica externa, también sin FK entre módulos.
  - `matricula VARCHAR NOT NULL`
  - `nombre_completo VARCHAR NOT NULL`
  - `carrera VARCHAR NOT NULL`
  - `semestre SMALLINT NOT NULL`
  - `periodo_clave VARCHAR NOT NULL`
  - `estado VARCHAR NOT NULL`: por ejemplo `EMITIDA` o `CANCELADA`.
  - `emitida_en TIMESTAMPTZ NOT NULL`
  - `created_at TIMESTAMPTZ NOT NULL`
  - Índice por (`alumno_id`, `emitida_en`).
  - Las columnas de `matricula` a `periodo_clave` son una copia de los datos del alumno en el momento de emitir. Así la constancia no cambia si después se modifica el expediente.
- `folios`
  - `anio SMALLINT PRIMARY KEY`
  - `ultimo_numero INTEGER NOT NULL`
  - El número se incrementa en la misma transacción que inserta la constancia, bloqueando la fila. Así dos emisiones al mismo tiempo no repiten folio. El formato del folio es `CONST-AAAA-NNNNNN`.

### Módulo `notificaciones`

- `notificacion_envios`
  - `id UUID PRIMARY KEY`
  - `constancia_id UUID NOT NULL`: referencia lógica externa, sin FK entre módulos.
  - `alumno_id UUID NOT NULL`: referencia lógica externa, sin FK entre módulos.
  - `tipo VARCHAR NOT NULL`, por ejemplo `CONSTANCIA_LISTA`.
  - `estado VARCHAR NOT NULL`
  - `enviado_en TIMESTAMPTZ NULL`
  - `created_at TIMESTAMPTZ NOT NULL`
  - `UNIQUE (constancia_id, tipo)` evita registrar el mismo aviso dos veces. Se registra el intento y se escribe el aviso simulado en el log.

El correo del alumno no se copia a notificaciones: se consulta al módulo `alumnos` por su API pública en el momento del aviso. El contrato de constancias expone eventos y DTOs, nunca entidades JPA.

## Estructura de paquetes

```
com.constancias
├── ConstanciasApplication.java
├── alumnos
│   ├── api                # contratos públicos: consultar alumno, inscripción vigente (DTOs)
│   ├── application        # casos de uso de alumnos e inscripciones
│   ├── domain             # Alumno, Periodo, Inscripcion y regla de inscripción vigente
│   ├── infrastructure
│   │   └── persistence    # entidades JPA y repositorios
│   └── web
├── constancias
│   ├── api                # contrato de consulta y evento ConstanciaEmitida
│   ├── application        # caso de uso de emisión y coordinación
│   ├── domain             # Constancia, Folio y reglas de emisión
│   ├── infrastructure
│   │   └── persistence    # persistencia y generación transaccional del folio
│   └── web
├── notificaciones
│   ├── api                # solo si otros módulos necesitan invocarlo
│   ├── application        # proceso de avisos y coordinación
│   ├── domain             # Aviso y reglas de despacho
│   └── infrastructure
│       ├── logging        # adaptador que simula el correo mediante log
│       └── persistence    # registro/idempotencia de despachos
└── shared                 # solo primitivas realmente transversales; sin entidades de dominio
```

Los paquetes `api` son la única parte que un módulo puede importar de otro. `constancias` depende de `alumnos.api` para validar la inscripción vigente. `notificaciones` depende de `constancias.api` para enterarse de las constancias emitidas y de `alumnos.api` para obtener el correo. Cada módulo es dueño de sus tablas, sus migraciones y sus adaptadores.

## Justificación y decisiones

- **SRP:** los casos de uso, las reglas de dominio, el transporte HTTP y la persistencia están separados. Cada módulo tiene una sola responsabilidad de negocio.
- **OCP:** se pueden agregar canales de aviso (por ejemplo, correo real) sustituyendo o agregando adaptadores, sin modificar el caso de uso de emisión.
- **LSP/ISP:** los contratos públicos son pequeños y específicos (validar inscripción vigente, consultar constancia) y no exponen repositorios ni modelos internos.
- **DIP:** las aplicaciones dependen de interfaces, y los adaptadores de Spring/JPA, HTTP y logging las implementan.
- Los IDs entre módulos son referencias lógicas que se validan por API pública. Evitar FK y navegación ORM entre módulos protege la propiedad de los datos y reduce el acoplamiento. Las FK dentro de cada módulo sí conservan la integridad local.
- La copia de los datos del alumno dentro de la constancia preserva el documento tal como se emitió.
- La tabla `folios` con bloqueo de fila garantiza folios únicos y consecutivos bajo concurrencia, y funciona igual en H2 y en PostgreSQL.
- El índice único parcial de `periodos` solo existe en PostgreSQL. H2 sirve para las pruebas unitarias, de aplicación y de persistencia portable, pero no demuestra esa restricción. Hay que validarla con una prueba específica en PostgreSQL cuando se pueda.
- **TDD:** comenzar con pruebas de las reglas de dominio y de los casos de uso, luego los adaptadores con H2, y al final una prueba específica en PostgreSQL para el índice parcial y la concurrencia de folios.

## Escalado

Separaría primero `notificaciones`. Es un consumidor de eventos con efectos secundarios, así que puede convertirse en un worker independiente y escalar sin sacar el flujo transaccional de emisión. Mantendría su comunicación mediante el contrato público y los eventos, sin acceso directo a la base de datos de constancias.

Si el cuello de botella fuera la emisión al inicio de cada semestre, entonces evaluaría extraer `constancias`.

## Secuencia de trabajo

1. Crear los paquetes `alumnos`, `constancias` y `notificaciones`, cada uno con un `package-info.java` que describa su contenido en una frase. Sin lógica de negocio. Terminado cuando `mvn test` pasa.
2. Crear las entidades JPA y los repositorios Spring Data de cada módulo, en su propio paquete y con los nombres de tabla de este esquema. Entre módulos solo se guardan IDs. Sin servicios ni controladores. Terminado cuando `mvn test` pasa.
3. Escribir primero las pruebas de las reglas de dominio (inscripción vigente, folio único, emisión) y después el código mínimo para que pasen.
4. Definir los contratos públicos (`api`), los casos de uso y los controladores de cada módulo.
5. Implementar el aviso simulado en el log con su registro de despacho.
6. Configurar PostgreSQL en Supabase y agregar las pruebas específicas del índice parcial y de la concurrencia de folios.

