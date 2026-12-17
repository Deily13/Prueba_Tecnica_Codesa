# Ejercicio práctico 

Proyecto Spring Boot (Java 21, Maven) y frontend en Angular. El backend precarga el mapa de personas del enunciado,
aplica las reglas de validación y procesamiento, y el frontend muestra el flujo paso a paso. En pantalla solo se 
muestran nombres; la edad aparece al seleccionar uno.

---

## 1. Enunciado

> Implementa una clase que procese las siguientes reglas:
> 1. **Recorrer** el `HashMap<String, Integer> personas` (Ana 25, Carlos 30, María -5, Juan 17, Laura 42, Pedro -12, Sofía 29, Diego 36, Elena -8, Miguel 33).
> 2. **Validaciones:** si la lista es `null` o está vacía → lanzar Exception. Si algún número es negativo → lanzar Exception e indicar el número inválido.
> 3. **Procesamiento:** retornar nombres y edades con números impares; ignorar los pares.
>
> Después: endpoint `POST /usuarios` que reciba un JSON con `nombre` y `edad`, un service que consuma el método anterior, validar que el nombre no sea vacío y la edad sea mayor que 0, y responder `400 Bad Request` con un mensaje si falla.

## 2. Enunciado
> 1. Implementa un endpoint POST /usuarios que reciba un JSON con nombre y edad.
> 2. Implementar un service que consuma el método creado en el paso 1 y traer en nombre y edad
que se recibe en el Json, Validar que el nombre no sea vacío y que la edad sea mayor que 0.
> 3. Si falla, retornar 400 Bad Request con un mensaje.
> 4. Tener en cuenta tipado de datos y buenas prácticas de desarrollo backend.


## 3. Enunciado
B. Ejercicio práctico
> 1. Crea un componente Angular que reciba un listado de nombre y edad vía @Input().
> 2. Renderiza una lista (*ngFor) mostrando nombre y edad mediante un servicio consumiendo el
controlador creado en el ejercicio anterior.
> 3. Agrega un input para filtrar por nombre el listado (case insensitive).
> 4. Se espera que del listado se envie la petición al back y se consulte la edad máxima, y también
que se permita filtrar y mostrar la edad en pantalla del nombre seleccionado, en pantalla solo
> 5. Se deben mostrar nombres. Tener en cuenta tipados e interfaces en el frontend y buenas
prácticas de desarrollo.


## 1. Enunciado y cómo se cumple

### Backend (Spring Boot)

| Requisito | Dónde se cumple |
|---|---|
| Recorrer el `HashMap` de personas | `ProcesadorPersonas.procesar()` recorre `entrySet()`. El mapa original del enunciado, con sus negativos, está en `UsuarioService.listaBase()` y se expone en `GET /usuarios/lista` |
| Mapa `null` o vacío lanza Exception | `ProcesadorPersonas.validar()` lanza `ValidacionException` (hereda de `Exception` vía `RuntimeException`). Un valor `null` dentro del mapa también se rechaza |
| Negativo lanza Exception con el número inválido | `validar()`: el mensaje incluye el valor y el nombre, por ejemplo `Número inválido (negativo): -8 para Elena` |
| Retornar solo impares, ignorar pares | `procesar()` + `esImpar()` (`numero % 2 != 0`) devuelve un `LinkedHashMap` con nombre y edad. Se expone en `POST /usuarios/procesar` |
| Endpoint `POST /usuarios` con JSON `nombre` y `edad` | `UsuarioController.procesar()` recibe `UsuarioRequest` |
| Service que consume el método del paso 1 | `UsuarioService.procesar()` y `UsuarioService.aplicarReglas()` llaman a `ProcesadorPersonas.procesar()` |
| Nombre no vacío y edad > 0 | `@NotBlank`, `@NotNull` y `@Positive` en `UsuarioRequest` |
| `400 Bad Request` con mensaje | `GlobalExceptionHandler` + `ErrorResponse`. Los errores inesperados responden `500` con un mensaje genérico |
| Tipado de datos y buenas prácticas | Secciones 3, 4 y 5 |

### Frontend (Angular)

| Requisito | Dónde se cumple |
|---|---|
| Componente que recibe el listado de nombre y edad por `@Input()` | `ListaPersonas`, con `@Input() personas` (además de `edadMaxima` y `titulo`) |
| Lista con `*ngFor` | `lista-personas.html`, sobre `personasFiltradas` |
| Servicio que consume el controlador del ejercicio anterior | `PersonaService`: `GET /usuarios/lista`, `POST /usuarios/procesar` y `POST /usuarios/edad-maxima` |
| Input para filtrar por nombre, sin distinguir mayúsculas | `personasFiltradas` compara con `toLowerCase()` |
| Enviar el listado al backend y consultar la edad máxima | `PersonaService.obtenerEdadMaxima()` → `POST /usuarios/edad-maxima` → `UsuarioService.edadMaxima()` |
| Mostrar la edad del nombre seleccionado | Ficha que aparece al pulsar un nombre |
| En pantalla solo nombres | La lista dibuja únicamente nombres. La edad se ve solo en la ficha, en el resultado de la edad máxima y en el mensaje de error del punto 2 |
| Tipado e interfaces | `models/persona.model.ts` (`Persona`, `PersonasRequest`, `EdadMaximaResponse`, `ApiError`, `Vista`) |

### Flujo con los datos del enunciado

Con el mapa original, el punto 2 lanza la excepción antes de que el punto 3 llegue a ejecutarse. Por eso la pantalla lo separa en pasos, siempre con los mismos datos y sin base de datos:

| Paso | Acción en pantalla | Resultado | Vista (`Mostrando`) |
|---|---|---|---|
| 1 | Abrir la página | Los 10 nombres del enunciado, en orden alfabético | Lista inicial |
| 2 | **Aplicar reglas** | El backend rechaza la lista y la pantalla muestra `Número inválido (negativo): -8 para Elena`. Elena es la primera con negativo en orden alfabético | Lista inicial |
| 3 | **Excluir inválidos** (aparece solo después del error) | Quedan 7 nombres: Ana, Carlos, Diego, Juan, Laura, Miguel y Sofía | Lista sin inválidos |
| 4 | **Aplicar reglas** | El backend devuelve solo los impares: Ana, Juan, Miguel y Sofía | Solo impares |
| 5 | **Restablecer lista** | Vuelve la lista inicial desde el paso 1 | Lista inicial |

En cualquier paso se puede:

- **Filtrar por nombre** escribiendo en el campo. Funciona sin distinguir mayúsculas y actúa sobre la lista que está a la vista.
- **Seleccionar un nombre** para ver su edad en la ficha. Si el nombre desaparece de la lista o del filtro, la ficha se limpia.
- **Consultar la edad máxima**, que el backend calcula sobre la lista a la vista: 42 en la lista inicial, 42 en la lista sin inválidos y 33 en solo impares.

Aclaraciones sobre el flujo:

- **La regla no cambia.** El backend sigue rechazando los negativos en cada llamada a `POST /usuarios/procesar`. 
- **Excluir inválidos** es una acción del usuario en la interfaz y solo modifica la lista que se envía.
- **Cada cambio de lista reinicia la edad máxima**, porque el resultado anterior pertenecía a otra lista.
- **En pantalla solo hay nombres.** La edad se ve únicamente en la ficha, en el resultado de la edad máxima y dentro del mensaje de error del punto 2, que exige indicar el número inválido.
---

## 2. Estructura del proyecto y por qué

Es una **arquitectura en capas**, la convención estándar en Spring Boot. Cada paquete tiene una sola responsabilidad y la dependencia va en una sola dirección.

### Backend (Spring Boot)

| Paquete | Función |
|---|---|
| `controller` | Recibe HTTP, aplica `@Valid` y delega. Sin lógica. |
| `service` | `UsuarioService` orquesta cada caso de uso: lista base, aplicar reglas, procesar una persona y calcular la edad máxima. `ProcesadorPersonas` tiene las reglas del enunciado. |
| `dto` | Contratos de entrada y salida de la API. `UsuarioRequest` exige edad positiva (`POST /usuarios`); `PersonaEdad` no, porque el listado inicial trae negativos y un máximo no necesita edades positivas. |
| `exception` | `ValidacionException` y el handler global que convierte las excepciones en respuestas `400` o `500` con el mismo formato. |


El flujo va en un solo sentido (controller → service → procesador), y cada capa se puede probar por separado.


Flujo de una petición:
```
Cliente → UsuarioController → UsuarioService → ProcesadorPersonas
              (HTTP)            (caso de uso)     (reglas del enunciado)
```
---
### Frontend (Angular)

| Carpeta | Función |
|---|---|
| `models` | Interfaces TypeScript (`Persona`, `PersonasRequest`, `EdadMaximaResponse`, `ApiError`, `Vista`) que reflejan los DTO del backend. |
| `services` | `PersonaService` es el único que conoce las URLs y convierte el mapa del backend en `Persona[]`. |
| `components` | `ListaPersonas` es un componente de presentación: recibe datos por `@Input()`, avisa por `@Output()`, filtra y muestra la ficha. No habla con el backend. |
| `pages` | `PersonasPage` orquesta el flujo: llama al servicio, guarda el estado con signals y se lo pasa al componente. |
| `proxy.conf.json` | En desarrollo reenvía `/usuarios` al backend y evita configurar CORS. |

### Flujo de una petición

```
Angular                                   Spring Boot
PersonasPage → PersonaService ──HTTP──▶ UsuarioController → UsuarioService → ProcesadorPersonas
 (estado)       (URLs y tipos)             (HTTP)             (caso de uso)     (reglas del enunciado)
      │
      ▼
ListaPersonas (solo muestra)
```

### Por qué esta estructura

- **Separar responsabilidades.** Si cambia el canal de entrada solo se toca el controller, y si cambia la forma de mostrar los datos solo se toca el componente.
- **Reglas del enunciado aisladas.** `ProcesadorPersonas` no depende de HTTP ni de Spring, y se prueba con tests unitarios sin levantar nada.
- **Contratos explícitos.** Los DTO y las interfaces de `models` fijan qué viaja entre las dos partes, con tipos en ambos lados.
- **Componente de presentación y página que orquesta.** `ListaPersonas` se reutiliza y se prueba solo con datos de entrada, y el acceso al backend queda concentrado en la página y el servicio.


## 3. Dónde se aplicaron las buenas prácticas

### Backend (Spring Boot)

| Práctica | Dónde | Qué aporta |
|---|---|---|
| **Controller sin lógica** | `UsuarioController` solo usa `@Valid`, delega al service y devuelve la respuesta | Controllers fáciles de leer y de mantener |
| **Inyección por constructor** con campos `final` | `UsuarioController`, `UsuarioService` | Dependencias explícitas e inmutables, y clases que se prueban sin Spring |
| **Validación en dos niveles** | Formato en el DTO (`@NotBlank`, `@NotNull`, `@Positive`) y reglas del enunciado en `ProcesadorPersonas` | La clase del paso 1 sigue protegida aunque se reutilice |
| **DTO distinto según el caso** | `UsuarioRequest` exige edad positiva (`POST /usuarios`); `PersonaEdad` no la exige (`POST /usuarios/edad-maxima`) | Cada endpoint valida lo que le corresponde, y el listado inicial con negativos no se rechaza al consultar la edad máxima |
| **`Integer` en lugar de `int`** | `UsuarioRequest`, `PersonaEdad` | Si el JSON no trae la edad, llega `null` y se detecta; con `int` quedaría en `0` en silencio |
| **DTOs inmutables con `record`** | paquete `dto` | Menos código repetitivo y datos que no cambian después de crearse |
| **Excepción propia** | `ValidacionException` | Se distingue un error de negocio esperado (`400`) de uno inesperado (`500`) |
| **Un solo manejador global de errores** | `GlobalExceptionHandler` con `@RestControllerAdvice` y `ErrorResponse` | Todas las respuestas de error tienen el mismo formato |
| **Respaldo para errores inesperados** | Handler de `Exception`: responde `500` con un mensaje genérico y deja el detalle solo en el log | No se filtran detalles internos al cliente |
| **Respetar los códigos de Spring** | El mismo handler conserva `404`, `405` y `415` | Un error del cliente no se convierte en un `500` |
| **Valores `null` dentro del mapa** | `ProcesadorPersonas.validar()` lanza `ValidacionException` antes de comparar | Evita un `NullPointerException` |
| **Orden estable del resultado** | `LinkedHashMap` en `procesar()` | La salida conserva el orden de recorrido de la entrada |
| **Dato normalizado en el service** | `UsuarioService` aplica `trim()` al nombre | La limpieza no ocurre en el controller |
| **Reglas aisladas del framework** | `ProcesadorPersonas` no depende de HTTP | Se prueba con tests unitarios sin levantar Spring |

### Frontend (Angular)

| Práctica | Dónde | Qué aporta |
|---|---|---|
| **Tipado estricto e interfaces** | `models/persona.model.ts`, sin `any` | Los contratos con el backend están declarados y el compilador detecta errores |
| **Un solo servicio para HTTP** | `PersonaService`, con `inject(HttpClient)` y URLs centralizadas | Si cambia una ruta, se cambia en un solo lugar |
| **Adaptar el dato en el servicio** | `PersonaService` convierte el mapa del backend en `Persona[]` ordenado | Los componentes reciben datos ya listos |
| **Componente de presentación y página contenedora** | `ListaPersonas` (solo `@Input()` / `@Output()`) y `PersonasPage` (orquesta) | El componente se reutiliza y se prueba sin backend |
| **Estado reactivo con signals** | `PersonasPage` | Funciona igual con o sin zone.js |
| **`ChangeDetectionStrategy.OnPush`** | `ListaPersonas`, `PersonasPage` | Menos ciclos de detección de cambios |
| **`trackBy` en `*ngFor`** | `ListaPersonas` | Angular no recrea las filas que no cambian |
| **Manejo de errores del backend** | `PersonasPage` extrae el `mensaje` del `ApiError` | El usuario ve el motivo real del rechazo |
| **Proxy en desarrollo** | `proxy.conf.json` | No hace falta abrir CORS en el backend |
| **Accesibilidad** | `label` ligado al input, `role="alert"` en el error, `aria-live` en la ficha, `aria-pressed` en los nombres, foco visible | La pantalla es usable con teclado y lector de pantalla |
| **Diseño responsive y movimiento reducido** | Rejillas flexibles, `@media (max-width: 52rem)` y `prefers-reduced-motion` | Se ve bien en móvil y respeta la preferencia del usuario |
| **Estilos con variables CSS** | `styles.css` define la paleta y la fuente | Un cambio de color se hace en un solo lugar |

### Pruebas y calidad

| Práctica | Dónde                                                                               |
|---|-------------------------------------------------------------------------------------|
| Tests unitarios sin Spring | `ProcesadorPersonasTest`, `UsuarioServiceTest`                                      |
| Tests del controller y del manejador de errores con `MockMvc` | `GlobalExceptionHandlerTest` (códigos `200`, `400`, `405`, `415`, `500`)            |
| Tests del frontend | Componente, servicio (con `HttpTestingController`) y página (con un servicio falso) |
| Medición de cobertura | JaCoCo (`target/site/jacoco/index.html`)                                            |
| Decisiones documentadas | Esta documentación                                                                  |

---

## 4. Por qué `UsuarioRequest`, `UsuarioResponse` y `ErrorResponse` son `record`

Son inmutables y no tienen lógica, solo transportan datos. Java genera constructor, accesores, `equals`, `hashCode` y `toString`.
 
| Record | Función |
|---|---|
| `UsuarioRequest` | JSON de entrada, con las reglas de validación |
| `UsuarioResponse` | Respuesta exitosa (`nombre`, `edad`, `edadImpar`) |
| `ErrorResponse` | Formato único de error (`status`, `mensaje`, `timestamp`) |


### `UsuarioRequest` – entrada del `POST /usuarios`
**Función:** representa el JSON que recibe el endpoint y declara sus reglas de validación.
Es el contrato de **entrada**.

### `UsuarioResponse` – respuesta exitosa
**Función:** define lo que devuelve la API cuando todo va bien. Devuelve el nombre normalizado, la edad y `edadImpar`, que indica si el resultado de `ProcesadorPersonas` incluyó a la persona. Esto da sentido a que el service consuma el método del paso 1 con una sola persona.
Es el contrato de **salida correcta**. Separarlo del request evita exponer o aceptar campos que no corresponden.

### `ErrorResponse` – respuesta de error
**Función:** da un formato único a todos los errores (`400` y `500`): código HTTP, mensaje legible y momento del error. El constructor secundario genera el `timestamp` automáticamente, así quien lo crea solo indica estado y mensaje.
Es el contrato de **salida con error**. Nota: Spring tiene una interfaz propia llamada `org.springframework.web.ErrorResponse`; por eso en el handler esa interfaz se usa con el nombre completo para evitar el choque de nombres.

---

## 5. Decisiones de diseño

1. **`edadImpar` en la respuesta.** El enunciado pide que el service "consuma el método del paso 1". Para una sola persona, se envuelve en `Map.of(nombre, edad)`, se procesa, y si el mapa resultante no está vacío la edad es impar. Es una decisión de diseño propia para darle uso real a esa llamada.
2. **Mapa de 10 personas.** Está en `UsuarioService.procesarListaBase()` y se expone en `GET /usuarios/lista` para demostrar el paso 1 por HTTP. El `HashMap` con doble llave `{{ }}` se mantiene porque el enunciado lo escribe así, aunque es un patrón poco recomendado (crea una subclase anónima). Una alternativa más limpia es `new HashMap<>(Map.of(...))`, que admite hasta 10 pares.
3. **Datos del endpoint `/lista` frente al enunciado.** Con los datos originales (negativos `-5`, `-12`, `-8`) el endpoint responde `400` por diseño. Si en `procesarListaBase()` se usan valores positivos, responde `200` con los impares. Ambos comportamientos están cubiertos en las pruebas de la sección 6.
4. **Orden en el mensaje de error.** `HashMap` no garantiza el orden de recorrido, así que con varios negativos el mensaje puede mencionar cualquiera de ellos.
5. **`RuntimeException` y no `Exception` comprobada.** Cumple "lanzar Exception" y evita obligar a cada capa a declarar `throws`.

---

## 6 Cómo probar

1. Ejecuta la aplicación:
   ```bash
   .\mvnw.cmd spring-boot:run
   ```
   La API queda en `http://localhost:8080`.

2. En Postman:
  - `POST /usuarios` con `{"nombre":"Ana","edad":25}` responde 200 con `edadImpar: true`.
  - Nombre vacío, edad `0`, edad ausente o edad `"abc"` responden 400.
  - `GET /usuarios/lista` procesa el mapa del enunciado.
  - ### 6.3 Pruebas manuales con Postman

#### `POST http://localhost:8080/usuarios`

En Postman: **Body > raw > JSON**.

| # | Body | Resultado esperado |
|---|---|---|
| 1 | `{"nombre":"Ana","edad":25}` | `200` → `{"nombre":"Ana","edad":25,"edadImpar":true}` |
| 2 | `{"nombre":"Carlos","edad":30}` | `200` → `{"nombre":"Carlos","edad":30,"edadImpar":false}` |
| 3 | `{"nombre":"","edad":25}` | `400` → `nombre: El nombre no puede estar vacío` |
| 4 | `{"nombre":"   ","edad":25}` | `400` → `nombre: El nombre no puede estar vacío` |
| 5 | `{"nombre":"Juan","edad":0}` | `400` → `edad: La edad debe ser mayor que 0` |
| 6 | `{"nombre":"María","edad":-5}` | `400` → `edad: La edad debe ser mayor que 0` |
| 7 | `{"nombre":"Juan"}` | `400` → `edad: La edad es obligatoria` |
| 8 | `{"edad":25}` | `400` → `nombre: El nombre no puede estar vacío` |
| 9 | `{"nombre":"Juan","edad":"abc"}` | `400` → `JSON inválido o con tipos de datos incorrectos` |
| 10 | `{"nombre":"Juan","edad":25.5}` | `400` → `JSON inválido o con tipos de datos incorrectos` |


3. Tests:
   ```bash
   .\mvnw.cmd clean test
   ```

4. Cobertura: abre `target/site/jacoco/index.html`, o en IntelliJ usa *Run with Coverage*.
