# ADDcar · Migración a REST

Práctica de migración de la aplicación **ADDcar** (gestión de un concesionario de coches) desde un controlador MVC con vistas HTML a una **API REST** que trabaja con JSON, manteniendo la arquitectura **Clean Architecture + Vertical Slicing**.

**Autores:** David Hoyas Navarro, Aaron Gómez Ventero, David Oliva Huelamo
**Versión:** 2.0.1 · **Stack:** Java 17, Spring Boot 4.2.0, MapStruct, Lombok, Bean Validation

---

## Índice

1. [Objetivo](#1-objetivo)
2. [Estructura del proyecto](#2-estructura-del-proyecto)
3. [Cambios en el controlador](#3-cambios-en-el-controlador)
4. [Endpoints resultantes](#4-endpoints-resultantes)
5. [Gestión de errores con ProblemDetail](#5-gestión-de-errores-con-problemdetail)
6. [Mejora de la enumeración `ApiError`](#6-mejora-de-la-enumeración-apierror)
7. [Mensajes de error (`messages.properties`)](#7-mensajes-de-error-messagesproperties)
8. [Mejoras adicionales sobre el enunciado](#8-mejoras-adicionales-sobre-el-enunciado)
9. [Pruebas](#9-pruebas)
10. [Cómo ejecutar](#10-cómo-ejecutar)

---

## 1. Objetivo

Pasar de una aplicación que devolvía vistas HTML a un servicio REST que:

- Expone recursos mediante URI versionadas (`/api/v1/coches`).
- Usa los verbos HTTP estándar (`GET`, `POST`, `PUT`, `DELETE`).
- Devuelve códigos de estado significativos (`200`, `201`, `204`, `400`, `404`, `500`).
- Representa tanto los datos como los errores en **JSON**.

## 2. Estructura del proyecto

El slice `coche` conserva sus capas de Clean Architecture. El controlador y los DTOs viven en `web/rest`, y lo compartido está en el slice `common`.

```
es.etg.daw.dawes.addcar
├── ADDcarApplication.java
├── common
│   ├── domain/error
│   │   └── EntityNotFoundException.java
│   └── infrastructure/web/error
│       ├── ApiError.java
│       └── GlobalExceptionHandler.java
└── coche
    ├── domain
    │   ├── model/            (Coche, enums)
    │   ├── repository/       (CRUDRepository, CocheRepository)
    │   └── error/            (CocheNotFoundException)
    ├── application
    │   ├── command/          (CreateCocheCommand, EditCocheCommand)
    │   ├── usecase/          (Create/Find/Edit/DeleteCocheUseCase)
    │   └── service/          (Create/Find/Edit/DeleteCocheService)
    └── infrastructure
        ├── config/           (CocheConfig)
        ├── db/repository/mock/
        ├── mapper/           (CocheMapper)
        └── web
            ├── rest
            │   ├── controller/   (CocheController)
            │   └── dto/          (CocheRequest, CocheResponse)
            └── validation/       (CocheCoherente, CocheCoherenteValidator)
```

## 3. Cambios en el controlador

| Antes (MVC) | Ahora (REST) |
|---|---|
| `@Controller` | `@RestController` |
| `@RequestMapping("/coches")` | `@RequestMapping("/api/v1/coches")` |
| Métodos que devuelven vistas/HTML | Métodos que devuelven `ResponseEntity<T>` con JSON |
| `@ResponseBody` / `@ResponseStatus` | Eliminados: son redundantes con `@RestController` y `ResponseEntity` |
| Formularios que simulaban PUT/DELETE | Verbos HTTP reales |
| Creación devolvía `200` | Creación devuelve `201 Created` + cabecera `Location` |

Detalles importantes:

- **`@RequestBody` en el POST y el PUT.** Sin esta anotación Spring no deserializa el JSON hacia `CocheRequest`.
- **`201 Created` con `Location`.** Se construye con `ServletUriComponentsBuilder` apuntando a `/api/v1/coches/{id}`.
- **`204 No Content`** en el borrado, sin cuerpo.
- Los handlers de excepciones que estaban en el controlador se trasladaron al `GlobalExceptionHandler`.

## 4. Endpoints resultantes

URI base: `/api/v1/coches`

| Operación | Método | URI | Éxito | Errores posibles |
|---|---|---|---|---|
| Listar coches | `GET` | `/api/v1/coches` | `200 OK` | `500` |
| Obtener coche por ID | `GET` | `/api/v1/coches/{id}` | `200 OK` | `400`, `404`, `500` |
| Crear coche | `POST` | `/api/v1/coches` | `201 Created` | `400`, `500` |
| Actualizar coche | `PUT` | `/api/v1/coches/{id}` | `200 OK` | `400`, `404`, `500` |
| Eliminar coche | `DELETE` | `/api/v1/coches/{id}` | `204 No Content` | `400`, `404`, `500` |

## 5. Gestión de errores con `ProblemDetail`

El `GlobalExceptionHandler` pasa a ser un `@RestControllerAdvice` que devuelve siempre un `ProblemDetail`. Es el formato estándar de Spring para errores REST (`application/problem+json`) y ya incluye `title`, `status`, `detail`, `instance` y `properties`, por lo que se **elimina la clase `CustomResponse`**, que dejó de tener uso.

El handler es un orquestador: recibe la excepción, elige el `ApiError` correspondiente y delega la construcción en el método `buildProblem`.

| Excepción | Estado HTTP | `ApiError` |
|---|---|---|
| `MethodArgumentNotValidException` (falla `@Valid`) | 400 | `VALIDATION` |
| `HttpMessageNotReadableException` (JSON mal formado, enum inválido) | 400 | `BAD_REQUEST` |
| `MethodArgumentTypeMismatchException` (id no numérico) | 400 | `BAD_REQUEST` |
| `EntityNotFoundException` (y `CocheNotFoundException`) | 404 | `NOT_FOUND` |
| `NullPointerException` | 500 | `INTERNAL` |
| Cualquier otra `Exception` | 500 | `GENERIC` |

Todos los errores incluyen además la propiedad `timestamp`, y los de validación una propiedad `errors` con los mensajes agrupados por campo.

**Ejemplo de respuesta de validación (`400`):**

```json
{
  "type": "about:blank",
  "title": "Error de validación",
  "status": 400,
  "detail": "La petición contiene datos inválidos",
  "instance": "/api/v1/coches",
  "timestamp": "2026-12-16T20:15:42.123",
  "errors": {
    "precio": ["El precio del coche no puede ser superior a 1000000"],
    "cilindrada": ["Si no es eléctrico, la cilindrada debe ser mayor que 0"]
  }
}
```

## 6. Mejora de la enumeración `ApiError`

> Apartado solicitado en el enunciado: refactorización de la enumeración y de cómo se introducen los mensajes.

La enumeración del enunciado repetía los prefijos de las claves como literales dentro del constructor de cada valor, y no cubría todos los casos de error de la API. Se han hecho estos cambios:

1. **Prefijos como constantes con nombre** (`PREFIX_VALIDATION`, `PREFIX_NOT_FOUND`...), sin literales mezclados con la declaración de los valores.
2. **Nuevo valor `NOT_FOUND` (404).** Con la versión original, borrar o editar un id inexistente terminaba en el handler genérico y devolvía un `500`.
3. **Nuevo valor `BAD_REQUEST` (400).** Cubre JSON mal formado, enums inválidos e ids no numéricos, que antes se convertían en `500`.
4. **Fuente única de verdad.** Toda la información de un error (estado HTTP y claves de título y detalle) vive solo en `ApiError`. El `GlobalExceptionHandler` no conoce prefijos ni claves.

```java
public enum ApiError {

    VALIDATION(HttpStatus.BAD_REQUEST, ApiError.PREFIX_VALIDATION),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, ApiError.PREFIX_BAD_REQUEST),
    NOT_FOUND(HttpStatus.NOT_FOUND, ApiError.PREFIX_NOT_FOUND),
    INTERNAL(HttpStatus.INTERNAL_SERVER_ERROR, ApiError.PREFIX_INTERNAL),
    GENERIC(HttpStatus.INTERNAL_SERVER_ERROR, ApiError.PREFIX_GENERIC);

    private static final String PREFIX_VALIDATION = "error.validation";
    private static final String PREFIX_BAD_REQUEST = "error.bad_request";
    private static final String PREFIX_NOT_FOUND = "error.not_found";
    private static final String PREFIX_INTERNAL = "error.internal";
    private static final String PREFIX_GENERIC = "error.generic";

    private static final String TITLE_SUFFIX = ".title";
    private static final String DETAIL_SUFFIX = ".detail";
    // ...
}
```

**Refactorización de los mensajes en el resto de clases.** Se aplicó la misma idea a la validación: los textos que estaban escritos dentro de `CocheCoherenteValidator` y `CocheCoherente` pasaron a `messages.properties`, referenciados desde el código con claves `{coche.valid.coherente.*}`. Además, los límites numéricos de los mensajes (precio, cilindrada, CV, año, stock) se obtienen de la propia anotación con `{value}`, de modo que ya no se repiten en tres sitios.

## 7. Mensajes de error (`messages.properties`)

```properties
error.validation.title=Error de validación
error.validation.detail=La petición contiene datos inválidos
error.bad_request.title=Petición incorrecta
error.bad_request.detail=El formato de la petición no es válido
error.not_found.title=Recurso no encontrado
error.not_found.detail=No se ha encontrado el recurso solicitado
error.internal.title=Error interno
error.internal.detail=Se ha producido un error interno en el servidor
error.generic.title=Error inesperado
error.generic.detail=Se ha producido un error inesperado
```

> El fichero se llama `messages.properties` (con "s"), que es el nombre que Spring Boot carga por defecto. El enunciado lo menciona como `message.properties`, y con ese nombre no se cargaría.

## 8. Mejoras adicionales sobre el enunciado

Al revisar el proyecto y el enunciado se detectaron y corrigieron estos puntos:

| Problema | Solución |
|---|---|
| Faltaba el manejo de `EntityNotFoundException`: un id inexistente daba `500` | Handler con `ApiError.NOT_FOUND` (404) |
| JSON mal formado, enum inválido o id no numérico daban `500` por el handler genérico | Handler con `ApiError.BAD_REQUEST` (400) |
| `common` dependía del slice `coche` (importaba su `EntityNotFoundException`) | `EntityNotFoundException` movida a `common/domain/error`; `CocheNotFoundException` la extiende |
| `GET /coches` con lista vacía devolvía `404` | Devuelve `200 OK` con `[]`, que es lo habitual en REST |
| Faltaba `GET /coches/{id}`, aunque la tabla de teoría lo incluye | Implementado en `FindCocheService` y `CocheController` |
| `CustomResponse` sin uso | Eliminada |
| `spring.mvc.hiddenmethod.filter.enabled=true` solo servía para formularios HTML | Eliminada de `application.properties` |
| `CocheMapper` con 13 `@Mapping` y 15 constantes repetidas | Simplificado con `@Mapping(target = ".", source = "request")` |
| `etiquetaGasolina()` y `etiquetaDiesel()` duplicadas en `Coche` | Unificadas en `etiquetaPorAnio(anioC, anioB)` |
| Mensajes de validación escritos en el código | Movidos a `messages.properties` |
| `@Min`/`@Max` sobre `double` (precio, cilindrada) | Sustituidos por `@DecimalMin`/`@DecimalMax` |

## 9. Pruebas

Se han probado con `curl`.

**Listar coches (`200`):**

```bash
curl -s http://localhost:8080/api/v1/coches | python3 -m json.tool
```

**Obtener por id (`200`) y no existente (`404`):**

```bash
curl -i http://localhost:8080/api/v1/coches/1
curl -i http://localhost:8080/api/v1/coches/999
```

**Id no numérico (`400`):**

```bash
curl -i http://localhost:8080/api/v1/coches/abc
```

**Crear un coche (`201` + `Location`):**

```bash
curl -i -X POST http://localhost:8080/api/v1/coches \
  -H "Content-Type: application/json" \
  -d '{"marca":"Seat","modelo":"Leon","foto":"https://cdn.ejemplo.es/leon.jpg","precio":24000,"anio":2020,"combustion":"GASOLINA","transmision":"MANUAL","traccion":"DELANTERA","tipoCarroceria":"COMPACTO","color":"Azul","cilindrada":1.5,"cv":110,"stock":1}'
```

**Forzar un error de validación (`400`):** precio por encima del máximo y cilindrada 0 en un coche de gasolina.

```bash
curl -i -X POST http://localhost:8080/api/v1/coches \
  -H "Content-Type: application/json" \
  -d '{"marca":"Seat","modelo":"Leon","precio":2000000,"anio":2020,"combustion":"GASOLINA","transmision":"MANUAL","traccion":"DELANTERA","tipoCarroceria":"COMPACTO","color":"Azul","cilindrada":0,"cv":110,"stock":1}'
```

**Enum inválido (`400`):**

```bash
curl -i -X POST http://localhost:8080/api/v1/coches \
  -H "Content-Type: application/json" \
  -d '{"marca":"Seat","modelo":"Leon","precio":24000,"anio":2020,"combustion":"FOO","transmision":"MANUAL","traccion":"DELANTERA","tipoCarroceria":"COMPACTO","color":"Azul","cilindrada":1.5,"cv":110,"stock":1}'
```

**Actualizar (`200`) y eliminar (`204`):**

```bash
curl -i -X PUT http://localhost:8080/api/v1/coches/1 \
  -H "Content-Type: application/json" \
  -d '{"marca":"Toyota","modelo":"Corolla","precio":23900,"anio":2021,"combustion":"GASOLINA","transmision":"AUTOMATICA","traccion":"DELANTERA","tipoCarroceria":"COMPACTO","color":"Rojo","cilindrada":1.8,"cv":140,"stock":4}'

curl -i -X DELETE http://localhost:8080/api/v1/coches/1
```

Resumen de resultados esperados:

| Prueba | Estado |
|---|---|
| `GET /coches` | 200 |
| `GET /coches/1` | 200 |
| `GET /coches/999` | 404 |
| `GET /coches/abc` | 400 |
| `POST` válido | 201 + `Location` |
| `POST` con datos inválidos | 400 |
| `POST` con enum inválido | 400 |
| `PUT /coches/999` | 404 |
| `DELETE /coches/1` | 204 |
| `DELETE /coches/999` | 404 |

## 10. Cómo ejecutar

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080/api/v1/coches`.