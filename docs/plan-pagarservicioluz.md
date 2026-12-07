# Plan del proyecto: Pagar servicio de Luz

## 1. Objetivo y alcance

Construir una aplicación web para que un operador localice un cliente por número de servicio, consulte su consumo y adeudo vigente, simule el cobro total con tarjeta y entregue un recibo en la misma vista.

El producto será un monolito modular Java 17 con Spring Boot y Maven, MySQL en ejecución y H2 en pruebas, más un frontend sencillo en HTML, CSS y JavaScript. Los módulos `clientes`, `consumo` y `pagos` expondrán interfaces públicas y no accederán directamente a las implementaciones ni tablas de los demás módulos.

### Incluido

- Búsqueda incremental por número de servicio desde el primer dígito, con límite sugerido de 10 coincidencias.
- Selección de cliente y consulta de consumo/adeudo vigente.
- Cobro simulado del adeudo total, validando el número de tarjeta con Luhn.
- Idempotencia mediante `Idempotency-Key` por intento de pago.
- Recibo con folio, cliente, periodo, importe pagado, fecha y últimos cuatro dígitos de tarjeta.
- Validación de entradas, errores claros, persistencia transaccional y pruebas automatizadas.
- Datos semilla exclusivamente para desarrollo y pruebas.

### Fuera de alcance

- Integración con pasarela, autorización bancaria o procesamiento real de pagos.
- Abonos parciales, pagos de varios adeudos, gestión de clientes y autenticación/roles.
- Almacenamiento del número completo de tarjeta o del CVV. El frontend no solicitará CVV; el PAN solo estará en memoria durante la solicitud simulada y nunca se persistirá ni registrará.
- Despliegue en nube, observabilidad avanzada y separación inicial en microservicios.

## 2. Requerimientos funcionales

1. El operador puede escribir un número de servicio y recibir coincidencias desde el primer dígito; las consultas vacías no listan todos los clientes.
2. La búsqueda devuelve como máximo 10 clientes, ordenados de forma estable, y solo clientes activos.
3. El operador puede seleccionar una coincidencia y consultar el periodo, kWh, importe original y saldo pendiente del adeudo vigente.
4. El sistema rechaza un cliente inexistente, sin consumo vigente o sin adeudo pendiente con un mensaje comprensible y sin ofrecer un cobro inválido.
5. El operador puede solicitar el cobro del saldo pendiente total ingresando un número de tarjeta.
6. El backend normaliza espacios y separadores permitidos, valida formato y checksum de Luhn antes de aceptar el pago. No devuelve el PAN.
7. El pago crea un folio único y guarda únicamente los últimos cuatro dígitos, importe, estado y metadatos necesarios del intento; nunca guarda PAN ni CVV.
8. La clave `Idempotency-Key` identifica el intento: repetir la misma clave devuelve el resultado original sin crear otro pago; reutilizarla para otra deuda o importe devuelve conflicto.
9. El pago y la liquidación del adeudo se confirman en una sola transacción. Solicitudes concurrentes no pueden liquidar/cobrar dos veces el mismo adeudo.
10. El recibo aparece en el área de consumo y puede recuperarse mediante el folio.
11. Todas las entradas y límites se validan en cliente y servidor; el servidor es la autoridad y entrega errores estructurados con mensajes accionables.

## 3. Requerimientos no funcionales

- **Seguridad de datos:** no persistir ni registrar PAN/CVV, ni incluirlos en excepciones, telemetría o respuestas. No recolectar CVV. Limitar acceso a datos personales y usar HTTPS al desplegar.
- **Rendimiento:** búsqueda acotada con índice sobre número de servicio; objetivo inicial p95 menor a 300 ms bajo carga de desarrollo acordada y dataset representativo.
- **Consistencia:** transacciones ACID para pago/saldo, restricciones únicas y bloqueo/versionado ante concurrencia.
- **Disponibilidad y claridad:** errores HTTP coherentes, mensajes en español y estados de interfaz de carga, vacío y error.
- **Mantenibilidad:** dependencias entre módulos solo por interfaces públicas; lógica de negocio testeable sin framework ni base de datos.
- **Accesibilidad básica:** etiquetas asociadas, navegación por teclado, foco visible y mensajes de estado accesibles.
- **Compatibilidad:** Java 17, Maven, MySQL; H2 para pruebas automatizadas.
- **Calidad:** pruebas unitarias, integración y UI/API adecuadas, CI ejecutando el conjunto relevante.

## 4. Historias de usuario y criterios de aceptación

### HU-1 — Encontrar cliente mientras escribo

Como operador, quiero ver coincidencias al teclear el número de servicio para localizar al cliente rápidamente.

- Al ingresar el primer dígito se consulta el backend y se muestran coincidencias parciales por prefijo.
- Se muestran como máximo 10 resultados y no se ejecuta una búsqueda vacía.
- Al no haber coincidencias se muestra un estado vacío; ante fallo de red se muestra un error y se permite reintentar.
- La respuesta tardía de una búsqueda anterior no reemplaza resultados de una consulta más reciente; el frontend limita solicitudes con debounce y/o cancelación.
- Entrada con espacios se normaliza; caracteres no permitidos se rechazan con validación clara.
- Prefijos con muchos resultados no exceden el límite ni provocan consulta sin índice.

### HU-2 — Seleccionar cliente y consultar adeudo

Como operador, quiero seleccionar un resultado y ver sus datos de consumo para confirmar que cobraré al cliente correcto.

- La vista muestra nombre, número de servicio parcialmente oculto, periodo, kWh, importe original y saldo pendiente.
- Cambiar selección reemplaza datos anteriores y limpia el estado del formulario/recibo previo.
- Cliente inexistente, inactivo, sin consumo o con adeudo liquidado produce estado informativo; no se habilita el cobro.
- Valores monetarios se presentan con dos decimales y moneda explícita; kWh se muestra con precisión definida por el dominio.

### HU-3 — Cobrar adeudo con tarjeta

Como operador, quiero simular el cobro total del adeudo para registrar el pago y entregar el recibo.

- Una tarjeta de formato válido que pasa Luhn produce un pago por el saldo vigente exacto, un folio único y adeudo liquidado.
- Formato vacío, caracteres no permitidos, longitud fuera de rango o checksum inválido se rechazan antes de persistir.
- El PAN solo se recibe para la operación en memoria; ni la base de datos, logs, errores ni respuesta contienen el PAN o CVV.
- No se solicita CVV ni se simula una autorización real.
- Si no hay saldo pendiente, el pago se rechaza sin registro de cobro.
- Si ocurre un error de persistencia, no queda pago confirmado sin liquidación correspondiente ni viceversa.
- Si dos solicitudes concurrentes intentan liquidar el mismo adeudo, solo una puede cobrarlo; la otra recibe el resultado idempotente si comparte clave, o conflicto si es un intento distinto.

### HU-4 — Reintentar y consultar recibo

Como operador, quiero reintentar una solicitud sin duplicar el cobro y recuperar su recibo.

- Repetir una solicitud con la misma `Idempotency-Key` y la misma deuda devuelve el mismo folio y resultado sin nuevo cargo.
- La clave se persiste con restricción única; una carrera de reintentos no crea pagos duplicados.
- Reutilizar la clave para una deuda/importe diferente devuelve `409 Conflict` con explicación clara.
- Un intento nuevo para un adeudo ya liquidado no genera otro pago.
- Consultar un folio existente devuelve los datos del recibo, incluyendo solo los últimos cuatro dígitos.
- Consultar folio inexistente devuelve `404` sin datos sensibles.

### HU-5 — Usar la pantalla con claridad

Como operador, quiero entender el estado de cada paso para evitar errores de cobro.

- Hay estados de carga, vacío, error y éxito, con acciones de reintento donde corresponda.
- El botón de pago se deshabilita durante el envío y la interfaz conserva la clave de idempotencia para reintentar la misma operación.
- Los mensajes de validación son visibles, asociados al campo y accesibles por teclado/lector de pantalla.

## 5. Esquema relacional propuesto

Usar migraciones versionadas (Flyway o el estándar elegido al iniciar el repositorio) y restricciones explícitas. Nombres SQL en `snake_case`; tipos monetarios `DECIMAL`, nunca coma flotante.

### `clientes`

| Columna | Tipo/Regla |
|---|---|
| `id` | BIGINT, PK |
| `numero_servicio` | VARCHAR(20), NOT NULL, UNIQUE e indexado |
| `nombre` | VARCHAR(150), NOT NULL |
| `activo` | BOOLEAN, NOT NULL |
| `created_at`, `updated_at` | TIMESTAMP, NOT NULL |

### `consumos`

| Columna | Tipo/Regla |
|---|---|
| `id` | BIGINT, PK |
| `cliente_id` | BIGINT, NOT NULL, FK → `clientes.id`, indexado |
| `periodo_inicio`, `periodo_fin` | DATE, NOT NULL; inicio ≤ fin |
| `kwh` | DECIMAL(12,3), NOT NULL, ≥ 0 |
| `importe` | DECIMAL(12,2), NOT NULL, ≥ 0 |
| `created_at` | TIMESTAMP, NOT NULL |

Restricción única para (`cliente_id`, `periodo_inicio`, `periodo_fin`).

### `adeudos`

| Columna | Tipo/Regla |
|---|---|
| `id` | BIGINT, PK |
| `consumo_id` | BIGINT, NOT NULL, UNIQUE, FK → `consumos.id` |
| `importe_original` | DECIMAL(12,2), NOT NULL, > 0 |
| `saldo_pendiente` | DECIMAL(12,2), NOT NULL, entre 0 e `importe_original` |
| `estado` | VARCHAR(16), NOT NULL (`PENDIENTE`, `LIQUIDADO`) |
| `version` | BIGINT, NOT NULL, para control optimista si aplica |
| `updated_at` | TIMESTAMP, NOT NULL |

El cliente del adeudo se obtiene por la relación adeudo → consumo → cliente; evitar duplicar `cliente_id` y permitir inconsistencias.

### `pagos`

| Columna | Tipo/Regla |
|---|---|
| `id` | BIGINT, PK |
| `adeudo_id` | BIGINT, NOT NULL, UNIQUE, FK → `adeudos.id` (un pago total exitoso por adeudo) |
| `idempotency_key` | VARCHAR(128), NOT NULL, UNIQUE |
| `importe` | DECIMAL(12,2), NOT NULL, > 0 |
| `tarjeta_ultimos4` | CHAR(4), NOT NULL |
| `folio` | VARCHAR(40), NOT NULL, UNIQUE |
| `estado` | VARCHAR(16), NOT NULL (`APROBADO` para la simulación inicial) |
| `fecha_pago` | TIMESTAMP, NOT NULL |

No añadir columnas para PAN, CVV ni hash del PAN. La clave idempotente queda asociada al pago confirmado. Si se modelan intentos fallidos en una fase futura, separar esos intentos y excluir por diseño cualquier dato de tarjeta completo.

## 6. Estructura de paquetes del backend

```text
src/main/java/.../luz/
├── LuzApplication.java
├── shared/
│   ├── api/                 # ErrorResponse, manejo centralizado de errores
│   └── validation/          # Validadores y restricciones reutilizables
├── clientes/
│   ├── api/                 # ClienteController, request/response DTOs
│   ├── application/         # BuscarClientes, ObtenerCliente
│   ├── domain/              # Cliente, reglas y repositorio de dominio
│   └── infrastructure/      # JPA, adaptadores y consultas de búsqueda
├── consumo/
│   ├── api/                 # ConsumoController y DTOs de consulta
│   ├── application/         # ConsultarConsumoYAdeudo
│   ├── domain/              # Consumo, Adeudo y puertos
│   └── infrastructure/      # JPA y adaptadores
└── pagos/
    ├── api/                 # PagoController, DTOs y recibo
    ├── application/         # RegistrarPago, ConsultarRecibo
    ├── domain/              # Pago, Folio, validador Luhn, puertos
    └── infrastructure/      # JPA, transacciones y simulador de pago
```

`api` en cada módulo significa API pública del módulo; controladores HTTP son adaptadores de entrada. Los otros módulos dependen de interfaces/casos de uso públicos, nunca de entidades JPA o repositorios internos. La composición de dependencias se mantiene en la aplicación raíz.

### Decisiones justificadas por SOLID

- **S — Responsabilidad única:** casos de uso coordinan acciones; entidades aplican reglas; adaptadores manejan HTTP/JPA; el validador Luhn es una política enfocada.
- **O — Abierto/cerrado:** la simulación de pago implementa un puerto público; una pasarela futura podría añadirse como implementación sin reescribir el caso de uso.
- **L — Sustitución de Liskov:** adaptadores de repositorio y procesador cumplen contratos con resultados y errores definidos, permitiendo sustituir H2/MySQL o simulador sin alterar reglas.
- **I — Segregación de interfaces:** exponer contratos pequeños (`BuscarClientes`, `ConsultarAdeudo`, `RegistrarPago`) en vez de un servicio general que obligue a dependencias innecesarias.
- **D — Inversión de dependencias:** aplicación/dominio dependen de puertos; Spring inyecta adaptadores de infraestructura. Entre módulos se invocan únicamente contratos públicos.

## 7. Estructura del frontend

```text
src/main/resources/static/
├── index.html
├── css/
│   └── styles.css
└── js/
    ├── app.js                 # Coordinación del flujo y estado de pantalla
    ├── api.js                 # Llamadas HTTP y traducción de errores API
    ├── clientes.js            # Búsqueda incremental y selección
    ├── consumo.js             # Consulta y presentación de consumo/adeudo
    └── pagos.js               # Validación de interacción, envío y recibo
```

Los módulos JS pueden ajustarse a ES modules y cargarse desde `index.html`. El frontend no calcula el cobro confiando en el cliente, no persiste el PAN/CVV y no escribe el PAN en almacenamiento local, URL, consola ni telemetría. La vista del recibo reutiliza el panel que muestra consumo.

## 8. Endpoints de API

Prefijo `/api`; JSON UTF-8. Respuesta de error común: `{ "code": "...", "message": "...", "fieldErrors": [...] }`, sin trazas internas ni datos de tarjeta.

| Método y ruta | Función | Resultado principal |
|---|---|---|
| `GET /api/clientes?numeroServicio={prefijo}&limit=10` | Buscar clientes activos por prefijo; mínimo un dígito, máximo 10 resultados | `200` con lista `id`, `numeroServicio` parcialmente oculto y `nombre`; `400` entrada inválida |
| `GET /api/clientes/{clienteId}/consumo-vigente` | Obtener el consumo más reciente y su adeudo asociado | `200` con `consumoId`, `clienteId`, `periodoInicio`, `periodoFin`, `kwh`, `importe`, `adeudoId`, `importeOriginal`, `saldoPendiente` y `estado`; `404` si falta el consumo o su adeudo |
| `POST /api/pagos` | Simular pago total del adeudo | Requiere `Idempotency-Key`; body: `adeudoId`, `numeroTarjeta`; `201` pago inicial o `200` repetición |
| `GET /api/pagos/{folio}` | Recuperar recibo | `200` recibo; `404` folio inexistente |

Para `POST /api/pagos`: `400` por formato/Luhn o campos inválidos, `404` por adeudo inexistente, `409` por adeudo liquidado o clave usada con otra operación, y `500` genérico sin información sensible ante error inesperado. Definir formato/longitud de `Idempotency-Key`, límites de texto y política de retención antes de implementar. El límite de búsqueda se valida en servidor y nunca permite superar 10.

La consulta de consumo devuelve el estado del adeudo asociado, incluso si está `LIQUIDADO`; un consumo sin adeudo asociado produce `404`. La selección se basa en el fin del período, con desempate por inicio del período e identificador.

## 9. Estrategia de pruebas con TDD

Trabajar en ciclos **Rojo → Verde → Refactor**: escribir primero una prueba de comportamiento que falle, implementar el mínimo, luego refactorizar preservando el conjunto. Las pruebas deben observar contratos y reglas, no detalles internos.

### Unitarias (rápidas, sin Spring ni DB)

- Búsqueda: prefijo mínimo, normalización, límite máximo, resultados vacíos e inactivos.
- Dominio de consumo/adeudo: importes, estado cobrable/liquidado y límites del saldo.
- Luhn: casos válidos, inválidos, longitudes no aceptadas, separadores permitidos y entradas vacías/no numéricas.
- Idempotencia: mismo intento devuelve el mismo resultado; cambio de adeudo/importe con la misma clave produce conflicto.
- Recibo: solo exponer últimos cuatro dígitos y campos públicos requeridos.

### Integración (Spring + H2)

- Controladores: contratos JSON, códigos HTTP, validación y errores claros.
- Repositorios: relaciones/FKs, restricciones únicas, orden y tope de búsqueda.
- Pago: transacción atómica entre pago y saldo, rollback ante fallo y persistencia sin PAN/CVV.
- Reintentos y solicitudes concurrentes: una sola fila de pago por adeudo/clave, mismo folio en reintento.
- Migraciones y dataset de prueba aislado; H2 configurado para detectar incompatibilidades relevantes con MySQL.

### Frontend/API end-to-end

- Flujo incremental desde un dígito → selección → consumo → pago → recibo en el mismo panel.
- Búsquedas fuera de orden, ausencia de resultados, error de red y reintento.
- Entradas de tarjeta inválidas no envían pago; éxito muestra folio y últimos cuatro solamente.
- Doble clic/reintento conserva clave idempotente y no duplica el pago.
- Verificación automatizada de que la interfaz no persiste ni imprime PAN/CVV.
- Pruebas manuales de teclado, foco y lector de pantalla básico.

En cada fase se ejecuta primero la prueba focalizada; al integrar, ejecutar todas las pruebas unitarias e integración afectadas. El pipeline debe ejecutar `mvn test` y pruebas de frontend disponibles antes de aceptar cambios. Añadir casos de regresión para cualquier defecto.

## 10. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Exposición accidental del PAN en logs, trazas o respuestas | DTOs/errores explícitos, redacción de logs, pruebas de ausencia de dato sensible; no recolectar CVV |
| Doble cobro por reintento, carreras o timeout | Clave idempotente con índice único, transacción, restricción única por adeudo, manejo de conflicto y pruebas concurrentes |
| Desfase entre pago y saldo | Actualización atómica con el pago y rollback probado |
| Búsqueda lenta o enumeración de clientes | Prefijo indexado, mínimo de un carácter, límite 10, solo campos mínimos y medir p95 |
| Diferencias MySQL/H2 | Migraciones SQL compatibles, pruebas adicionales de consultas/índices en MySQL antes de liberar |
| Dependencias cruzadas entre módulos | Revisiones de arquitectura y pruebas de límites; contratos públicos por módulo |
| Interfaz muestra datos obsoletos al teclear rápido | Debounce/cancelación y descarte de respuestas antiguas |
| Folios previsibles o colisionados | Generación aleatoria/UUID con restricción única y reintento controlado en colisión |
| Reglas de negocio incompletas para consumo vigente | Definir semántica y datos semilla antes de implementar; errores explícitos si hay cero o varios vigentes |
| Gestión de acceso no definida | Aclarar autenticación y privacidad antes de producción; no presentar el prototipo como listo para producción |

## 11. Fases de trabajo ordenadas

1. **Fundación y contratos**
   - Acordar nombres y reglas de dominio, versión de Spring Boot compatible con Java 17, formato de errores, definición de consumo/adeudo vigente y contratos públicos.
   - Configurar Maven, estructura modular, perfiles MySQL/H2, migraciones y carga semilla solo para desarrollo/pruebas.
   - **Pruebas TDD:** prueba inicial de contexto, migración y aislamiento de datos semilla; comprobar arranque con perfil de prueba.

2. **Módulo clientes**
   - Implementar entidad/puerto, búsqueda por prefijo, validación y endpoint con tope fijo de 10; añadir índice.
   - **Pruebas:** unitarias de búsqueda/validación primero; integración de filtro, orden, límite, cliente inactivo, prefijo vacío y consulta de un dígito.

3. **Módulo consumo**
   - Implementar relaciones consumo-adeudo y contrato público de consulta; exponer periodo, kWh, importe y saldo.
   - **Pruebas:** reglas de saldo y vigencia; integración de cero/uno/múltiples consumos, sin adeudo, liquidado y cliente inexistente.

4. **Módulo pagos**
   - Implementar Luhn, simulador, generación de folio, idempotencia y operación transaccional total.
   - **Pruebas:** Luhn y casos límite primero; integración de pago correcto, tarjeta inválida, rollback, replay, clave reutilizada con distinta operación, doble solicitud concurrente y ausencia de PAN/CVV almacenados.

5. **Frontend y flujo completo**
   - Construir formulario, resultados incrementales, panel de consumo, ingreso de tarjeta y recibo; estados y validaciones accesibles.
   - **Pruebas:** API/UI de debounce, selección, respuesta fuera de orden, errores, doble envío, éxito y exposición accidental de datos sensibles.

6. **Endurecimiento y entrega**
   - Ejecutar suite completa, probar perfil MySQL real, revisar índices/contratos/errores, documentar configuración y límites del simulador.
   - **Pruebas:** regresión completa, concurrencia, migración limpia, prueba de humo end-to-end y medición p95 con dataset representativo.

## 12. Candidato a separar primero al escalar

Separaría primero **pagos** del monolito, manteniendo inicialmente el contrato público de `RegistrarPago` como límite de extracción. Es el módulo con mayor aislamiento natural, requisitos de seguridad y evolución independiente (simulación a proveedor real), y concentra idempotencia y conciliación. La extracción debe esperar a que el contrato esté estable y requerirá definir comunicación confiable, autenticación servicio-a-servicio, consistencia y reconciliación; hasta entonces, conservarlo como módulo interno transaccional del monolito.
