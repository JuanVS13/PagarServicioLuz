---
name: nuevo-modulo
description: Úsala cuando necesites crear un módulo nuevo en com.luz dentro de luz/.
---

## Pasos
1. Crear el paquete `com.luz.<modulo>` en `luz/src/main/java/com/luz/<modulo>/` con su `package-info.java`.
2. Definir su interfaz o servicio público documentado con Javadoc, sin exponer repositorios a otros módulos.
3. Escribir una primera prueba que falle antes de implementar el comportamiento.
4. Implementar el código mínimo necesario para que la prueba pase.
5. Ejecutar `.\luz\mvnw.cmd -f luz\pom.xml verify`.
