## Comandos
- Probar y verificar: `.\luz\mvnw.cmd -f luz\pom.xml verify`
- Arrancar: `.\luz\mvnw.cmd -f luz\pom.xml spring-boot:run`

## Arquitectura
- Proyecto en Java 17 con Spring Boot y Maven en luz/, paquete base com.luz.
- Tres módulos: clientes, consumo y pagos. Entre módulos solo usar interfaces públicas; controladores sin repositorios directos.
- Pruebas con H2; MySQL en ejecución. Nunca guardar ni devolver PAN completo ni CVV en pagos.

## Reglas
- TDD: primero la prueba que falla antes de implementar.
- No cambiar ni borrar pruebas existentes para que pasen.
- Ejecutar `.\luz\mvnw.cmd -f luz\pom.xml verify` antes de terminar.
- Sin dependencias nuevas en pom.xml sin preguntar.
- Javadoc en clases y métodos públicos.

# Ramas de máximo 6 líneas
- main es producción; develop es integración.
- Antes de cambiar código, crea una rama desde develop del tipo que corresponda (feature/, bugfix/, chore/ o refactor/; los hotfix/ salen de main), en minúsculas y con guiones, por ejemplo feature/frontend-pagos.
- Nunca trabajes directo en main ni en develop.
- Al terminar, ejecuta `.\luz\mvnw.cmd -f luz\pom.xml verify`, haz commit en la rama y propón un título para el pull request.
