# AGENTS.md
## Comandos
- JDK 25 (PowerShell): `$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"; $env:PATH="$env:JAVA_HOME\bin;$env:PATH"`
- Probar: `.\mvnw.cmd verify`
- Arrancar con H2: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:h2:mem:constancias_manual --spring.datasource.username=sa --spring.datasource.password= --spring.h2.console.enabled=true --spring.jpa.hibernate.ddl-auto=create-drop"`
## Arquitectura
- Módulos en `com.constancias`: `alumnos` (`api`, `application`, `infrastructure`), `constancias` (`api`, `application`, `infrastructure`, `web`) y `notificaciones` (`api`, `infrastructure`); `api` contiene los contratos públicos.
- Entre módulos solo se importan tipos del paquete `api` del otro módulo; lo comprueba `ArquitecturaTest`.
- `constancias` usa `alumnos.api.ConsultaAlumnos` para confirmar la inscripción y `notificaciones.api.Notificador` para avisar la emisión.
- `alumnos` y `notificaciones` no importan otros módulos; `EmisionService` no referencia `NotificadorLog` ni `Logger`.
## Reglas
- Aplicar TDD: escribir una prueba que falle antes de implementar el cambio.
- No cambiar pruebas existentes para hacer que pasen.
- Ejecutar `.\mvnw.cmd verify` antes de terminar; debe terminar en `BUILD SUCCESS`.
- No agregar dependencias a `pom.xml` sin preguntar.
- Agregar Javadoc en español a las clases, interfaces y métodos públicos.
## Ramas
- `main` es producción; `develop` es integración.
- Antes de cambiar código, crear desde `develop` una rama del tipo que corresponda: `feature/`, `bugfix/`, `chore/` o `refactor/`; `hotfix/` sale de `main`.
- Usar nombres cortos, en minúsculas y con guiones, por ejemplo `feature/frontend-historial`.
- Nunca trabajar directo en `main` ni en `develop`.
- Al terminar, ejecutar `.\mvnw.cmd verify`, hacer commit en la rama y proponer un título para el pull request.
