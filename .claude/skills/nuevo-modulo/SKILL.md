---
name: nuevo-modulo
description: Se usa para crear un módulo nuevo en el proyecto Constancias, con su paquete, su contrato público en api y desarrollo guiado por pruebas (TDD).
---

# Crear un módulo nuevo en Constancias

Sustituye `<modulo>` por el nombre del módulo, en minúsculas.

1. Crear el paquete `com.constancias.<modulo>` con su `package-info.java`.
2. Definir en `com.constancias.<modulo>.api` una interfaz pública documentada con
   Javadoc en español. Es lo único que usarán los otros módulos.
3. Escribir una primera prueba que falle antes de implementar el comportamiento.
4. Implementar solo lo necesario para que la prueba pase.
5. Terminar ejecutando `.\mvnw.cmd verify`; debe terminar en `BUILD SUCCESS`.
