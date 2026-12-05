# Sistema de constancias de alumno inscrito

Aplicación del taller de desarrollo asistido por IA con Spring Boot, Java, JPA y H2.
Permite buscar alumnos por matrícula, consultar su inscripción y generar una constancia en pantalla.
Las actividades de TDD y SOLID están documentadas en [el informe técnico](docs/Informe_Tecnico_02b.pdf).

## Requisitos

- **JDK 25** instalado. El proyecto está configurado para Java 25.
- Un navegador web.
- Internet en la primera ejecución para descargar Maven y las dependencias.
- Una terminal abierta en la raíz del repositorio, donde está `pom.xml`.

No es necesario instalar Maven por separado: se incluye Maven Wrapper (`mvnw.cmd`).
Para la prueba local descrita aquí tampoco se necesita PostgreSQL ni Supabase.

## 1. Preparar la terminal

Elige el bloque correspondiente a tu terminal. Si Java está instalado en otra carpeta,
ajusta la ruta de `JAVA_HOME`.

### CMD (Símbolo del sistema)

```cmd
cd /d "C:\Users\RAM\Documents\GitHub\Codigo-Taller-Videos"
set "JAVA_HOME=C:\Program Files\Java\jdk-25"
set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
```

### PowerShell

```powershell
Set-Location "C:\Users\RAM\Documents\GitHub\Codigo-Taller-Videos"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
java -version
```

La versión mostrada debe ser 25. Estas variables se aplican a la terminal actual.
Si clonaste el repositorio en otra ubicación, cambia también la ruta del proyecto.

## 2. Iniciar el sistema con H2 en memoria

Ejecuta esta línea completa en CMD o PowerShell. Conserva las **comillas dobles**:

```text
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:h2:mem:constancias_manual --spring.datasource.username=sa --spring.datasource.password= --spring.h2.console.enabled=true --spring.jpa.hibernate.ddl-auto=create-drop"
```

Espera a que aparezca `Started ConstanciasApplication` y deja la terminal abierta.
La primera ejecución puede tardar mientras descarga dependencias.

| Dirección | Para qué sirve |
| --- | --- |
| [http://localhost:8080/](http://localhost:8080/) | Pantalla del sistema: buscar alumno, confirmar datos y generar constancia. |
| [http://localhost:8080/h2-console](http://localhost:8080/h2-console) | Consola de la base de datos: cargar los ejemplos y consultar lo guardado. |

La interfaz del sistema está en `src/main/resources/static/index.html`.
Spring Boot la sirve automáticamente en la dirección principal.
La consola H2 es una herramienta de base de datos, no la pantalla de constancias.

**Esta configuración es para pruebas locales.** Usa una base temporal y `create-drop`:
al detener la aplicación se pierden sus alumnos, inscripciones y constancias.
La siguiente sesión comienza vacía.

## 3. Cargar alumnos de ejemplo

La aplicación no incluye una pantalla de alta de alumnos ni carga datos automáticamente.
Por eso se deben insertar ejemplos antes de probar la búsqueda.

1. Abre la consola H2 con la aplicación encendida.
2. Completa los siguientes campos y pulsa **Connect**:

| Campo | Valor |
| --- | --- |
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:mem:constancias_manual` |
| User Name | `sa` |
| Password | Vacío |

3. Pega el siguiente SQL y pulsa **Run**. Ejecútalo **una sola vez por sesión**;
   repetir los INSERT genera errores de claves duplicadas.

```sql
INSERT INTO alumnos
(id, matricula, nombre_completo, correo, carrera, activo, created_at)
VALUES
('00000000-0000-0000-0000-000000000001',
 '2026001', 'Ana Ejemplo', 'ana@example.test',
 'Sistemas', TRUE, CURRENT_TIMESTAMP),
('00000000-0000-0000-0000-000000000002',
 '2026002', 'Luis Ejemplo', 'luis@example.test',
 'Sistemas', TRUE, CURRENT_TIMESTAMP);

INSERT INTO periodos
(id, clave, fecha_inicio, fecha_fin, vigente)
VALUES
('00000000-0000-0000-0000-000000000010',
 '2026-2', DATE '2026-08-01', DATE '2026-12-31', TRUE);

INSERT INTO inscripciones
(id, alumno_id, periodo_id, semestre, estatus, created_at)
VALUES
('00000000-0000-0000-0000-000000000020',
 '00000000-0000-0000-0000-000000000001',
 '00000000-0000-0000-0000-000000000010',
 3, 'ACTIVA', CURRENT_TIMESTAMP);
```

Los datos son ficticios. Ana tiene inscripción activa; Luis no tiene inscripción.
La implementación utiliza la bandera `vigente` del periodo, no la fecha actual,
para determinar su vigencia.

## 4. Probar el flujo de constancias

1. Abre [la pantalla del sistema](http://localhost:8080/).
2. Escribe `2026` en **ID / matrícula del alumno**.
3. En la zona derecha deben aparecer Ana y Luis. La búsqueda muestra hasta 20 coincidencias.
4. Selecciona **Ana Ejemplo**.
5. Comprueba que aparecen matrícula `2026001`, carrera Sistemas, semestre 3 y periodo `2026-2`.
6. Pulsa **Generar constancia**.
7. La constancia debe aparecer en la misma zona donde estaban los datos de confirmación,
   con un folio que comienza con `CONST-` y la fecha de emisión.
8. En la terminal debe aparecer el aviso simulado `Constancia lista`.

Para comprobar la persistencia, ejecuta en la consola H2:

```sql
SELECT folio, matricula, nombre_completo, semestre,
       periodo_clave, estado, emitida_en
FROM constancias;
```

Debe aparecer la constancia de Ana con estado `EMITIDA`.
Cada solicitud válida de generación crea una constancia nueva.

## 5. Probar escenarios de rechazo

| Acción | Resultado esperado |
| --- | --- |
| Buscar `999` | Mostrar `Sin coincidencias.` |
| Borrar todo el campo de matrícula | Limpiar coincidencias y detalles. |
| Buscar `2026002` y seleccionar a Luis | Mostrar un rechazo por no tener inscripción válida; no habilitar la generación. |
| Dar de baja la inscripción de Ana y volver a seleccionarla | Rechazar la confirmación. |
| Marcar su periodo como no vigente y volver a seleccionarla | Rechazar la confirmación. |

### Inscripción dada de baja

Ejecuta en H2:

```sql
UPDATE inscripciones
SET estatus = 'BAJA'
WHERE alumno_id = '00000000-0000-0000-0000-000000000001';
```

En la pantalla, borra la búsqueda, escribe de nuevo `2026001` y selecciona a Ana.
Debe aparecer el rechazo. Para restaurar su inscripción:

```sql
UPDATE inscripciones
SET estatus = 'ACTIVA'
WHERE alumno_id = '00000000-0000-0000-0000-000000000001';
```

### Periodo no vigente

Ejecuta en H2:

```sql
UPDATE periodos
SET vigente = FALSE
WHERE id = '00000000-0000-0000-0000-000000000010';
```

Repite la búsqueda y selección de Ana. Debe aparecer el rechazo.
Para restaurar el periodo:

```sql
UPDATE periodos
SET vigente = TRUE
WHERE id = '00000000-0000-0000-0000-000000000010';
```

Los rechazos no deben crear nuevas filas en `constancias`.
Una constancia emitida antes de estos cambios permanece guardada.

## 6. Ejecutar las pruebas automáticas

Abre otra terminal, entra en la raíz del proyecto y configura JDK 25 como en el paso 1.
Ejecuta:

```text
.\mvnw.cmd clean test
```

La suite documentada contiene **27 pruebas**. El resultado esperado es:

```text
Tests run: 27, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Las pruebas usan su propia base H2 `constancias_test`, separada de `constancias_manual`.
Sus resultados se generan en `target/surefire-reports/`.

Para ejecutar únicamente las diez pruebas iniciales del ciclo TDD:

```text
.\mvnw.cmd "-Dtest=InscripcionTest,EmisionServiceTest" test
```

## 7. Detener la aplicación

Presiona **Ctrl+C** en la terminal del servidor. Si CMD pregunta si deseas terminar
el trabajo por lotes, confirma. Al iniciar otra vez con la configuración temporal,
vuelve a cargar los INSERT del paso 3.

## Problemas frecuentes

| Problema | Qué revisar |
| --- | --- |
| `Unrecognized option: --spring.datasource.username=sa` | Copia el comando de arranque completo con comillas dobles. CMD no agrupa argumentos con comillas simples. |
| Error de versión de Java o `release version 25 not supported` | Configura `JAVA_HOME` hacia JDK 25 y comprueba `java -version` y `.\mvnw.cmd -v`. |
| `Port 8080 was already in use` | Detén la otra instancia. Si usas otro puerto, cambia también las direcciones del navegador. |
| El navegador no conecta | Revisa que el servidor siga encendido y que la terminal muestre el arranque exitoso. |
| No aparecen alumnos | Carga los datos en H2 y utiliza exactamente `jdbc:h2:mem:constancias_manual`. |
| H2 no muestra las tablas | Comprueba la JDBC URL y que la aplicación esté encendida; no crees otra base con una URL distinta. |
| Clave duplicada al cargar ejemplos | Los INSERT ya se ejecutaron en esta sesión. No es necesario repetirlos. |

## Alcance actual y documentación

- El ID que escribe el usuario es la matrícula; internamente se utilizan UUID.
- Se muestra la constancia como texto en pantalla, sin exportación a PDF ni firma oficial.
- No se muestra cantidad de materias porque el modelo todavía no almacena la carga académica.
- El aviso se simula en el log; no se envían correos reales.
- Las pruebas automáticas no sustituyen la comprobación manual completa en navegador.

Consulta [las actividades del video 02b](docs/actividades-02b.md),
[el informe técnico](docs/Informe_Tecnico_02b.pdf) y
[las evidencias del ciclo TDD](docs/evidencias-02b/).
