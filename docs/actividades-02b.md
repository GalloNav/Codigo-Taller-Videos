# Actividades del video 02b: constancias

Se adaptó TDD y SOLID al caso Generar constancia de alumno inscrito.

## Ejecución

Con JDK 25, en la raíz del proyecto:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Abrir http://localhost:8080/. No se cargaron datos de demostración fuera de las pruebas.
Las pruebas fuerzan H2 en memoria y revierten sus datos. Se conservó Spring Boot 4.2.0.
Surefire carga Mockito como agente para evitar el auto-adjuntado en Java 25.

## Evidencias

- `evidencias-02b/red.log`: 10 pruebas; 2 fallos y 8 errores con métodos pendientes.
- `evidencias-02b/green.log`: las mismas 10 pruebas aprobadas.
- `evidencias-02b/refactor.log`: 23 pruebas aprobadas tras refactorizar y ampliar integración.
- `evidencias-02b/final.log`: ejecución limpia, 27 aprobadas, sin fallos, errores ni omitidas.
- XML Surefire e inventario SHA-256 dentro de evidencias-02b.
- `Informe_Tecnico_02b.pdf`: actividades y análisis crítico de cada escenario.

## Alcance

La matrícula es el ID tecleable y UUID el ID interno. Se busca por fragmento (hasta 20),
se confirma inscripción activa en periodo vigente y alumno activo, se conserva una
instantánea y se invoca Notificador. La pantalla presenta la constancia como texto.
El folio es CONST-UUID, sin consecutivo anual. El aviso se simula en log, sin correo
real ni registro durable/deduplicación. Materias, autorización, pruebas en navegador,
concurrencia y restricciones exclusivas de PostgreSQL quedan documentadas como pendientes.
