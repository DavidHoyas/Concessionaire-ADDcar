# ADDcar · Documentación de la API REST

Práctica de documentación de la API REST de **ADDcar** con **SpringDoc (OpenAPI + Swagger UI)**, manteniendo la separación de capas de Clean Architecture: toda la documentación vive en la capa de adaptadores de entrada.

**Autores:** David Hoyas Navarro, Aaron Gómez Ventero, David Oliva Huelamo
**Versión:** 2.0.1 · **Stack:** Java 17, Spring Boot 4.2.0, SpringDoc 3.x

---

## Índice

1. [Objetivo](#1-objetivo)
2. [Diseño de la API](#2-diseño-de-la-api)
3. [Instalación y configuración de SpringDoc](#3-instalación-y-configuración-de-springdoc)
4. [Acceso a la documentación](#4-acceso-a-la-documentación)
5. [Información general de la API](#5-información-general-de-la-api)
6. [Anotaciones utilizadas](#6-anotaciones-utilizadas)
7. [Textos de documentación en constantes](#7-textos-de-documentación-en-constantes)
8. [Anotaciones compuestas para los errores](#8-anotaciones-compuestas-para-los-errores)
9. [DTOs documentados](#9-dtos-documentados)
10. [Buena práctica: la documentación solo en adaptadores](#10-buena-práctica-la-documentación-solo-en-adaptadores)
11. [SpringDoc frente a Spring REST Docs](#11-springdoc-frente-a-spring-rest-docs)
12. [Estructura final](#12-estructura-final)
13. [Decisiones y puntos a tener en cuenta](#13-decisiones-y-puntos-a-tener-en-cuenta)

---

## 1. Objetivo

La documentación de la API es el **contrato público** que expone el controlador REST. Sin ella, los consumidores (frontend, otros servicios, herramientas de integración) dependen de leer el código o de prueba y error.

Con esta práctica la API queda documentada con:

- Un documento **OpenAPI** generado automáticamente a partir del código.
- Una interfaz interactiva **Swagger UI** para explorar y probar los endpoints.
- Descripciones, ejemplos, restricciones y respuestas de error de cada operación.

## 2. Diseño de la API

URI base: `/api/v1/coches` (el versionado en la URI permite evolucionar el contrato sin romper a los clientes existentes).

| Operación | Método HTTP | URI | Código de éxito | Códigos de error |
|---|---|---|---|---|
| Listar coches | `GET` | `/api/v1/coches` | 200 OK | 500 |
| Obtener coche por ID | `GET` | `/api/v1/coches/{id}` | 200 OK | 400, 404, 500 |
| Crear coche | `POST` | `/api/v1/coches` | 201 Created | 400, 500 |
| Actualizar coche | `PUT` | `/api/v1/coches/{id}` | 200 OK | 400, 404, 500 |
| Eliminar coche | `DELETE` | `/api/v1/coches/{id}` | 204 No Content | 400, 404, 500 |

Los errores se devuelven en formato `application/problem+json` (`ProblemDetail`).

## 3. Instalación y configuración de SpringDoc

### Dependencia (`pom.xml`)

Para Spring Boot 4.x se usa SpringDoc 3.x. El starter incluye Swagger UI:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.2.0</version>
</dependency>
```

### `application.properties`

```properties
spring.application.name=addcar

# La versión se toma del pom.xml (Spring Boot filtra los @...@ con Maven)
api.version=@project.version@

# Documentación OpenAPI / Swagger UI
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operationsSorter=method
```

> Las propiedades `springdoc.info.title` y `springdoc.info.version` que aparecen en el material de la práctica **no existen en SpringDoc** y no tienen efecto. Los metadatos de la API se definen con un bean `OpenAPI` (ver apartado 5).

## 4. Acceso a la documentación

| Recurso | URL |
|---|---|
| Swagger UI (interfaz interactiva) | `http://localhost:8080/swagger-ui.html` |
| Documento OpenAPI (JSON) | `http://localhost:8080/api-docs` |
| Documento OpenAPI (YAML) | `http://localhost:8080/api-docs.yaml` |

Al haber cambiado la ruta con `springdoc.api-docs.path`, la ruta por defecto `/v3/api-docs` deja de estar disponible.

En Swagger UI los endpoints aparecen agrupados bajo la etiqueta **Coches**, y el botón **Try it out** permite ejecutar peticiones reales.

## 5. Información general de la API

Los metadatos (título, versión, descripción, contacto) se definen en un bean `OpenAPI`. La versión se lee de `api.version`, que a su vez viene del `pom.xml`, así que **no se duplica**.

```java
@Configuration
public class OpenApiConfig {

    public static final String API_TITLE = "API de ADDcar";
    public static final String API_DESCRIPTION = "API REST para la gestión de un concesionario de coches";
    public static final String API_CONTACT = "Equipo ADDcar";
    private static final String PROP_VERSION = "${api.version}";

    @Bean
    public OpenAPI openAPI(@Value(PROP_VERSION) String version) {
        return new OpenAPI().info(new Info()
                .title(API_TITLE)
                .version(version)
                .description(API_DESCRIPTION)
                .contact(new Contact().name(API_CONTACT)));
    }
}
```

## 6. Anotaciones utilizadas

| Anotación | Dónde | Para qué |
|---|---|---|
| `@Tag` | Controlador | Nombre y descripción del grupo de endpoints |
| `@Operation` | Método | `summary` (línea corta) y `description` (detalle) de la operación |
| `@ApiResponse` | Método | Código de estado, descripción y esquema del cuerpo de respuesta |
| `@Parameter` | Parámetro | Descripción y ejemplo del `{id}` |
| `@Schema` | DTO y campos | Nombre, descripción, ejemplo y obligatoriedad del modelo de datos |
| `@ArraySchema` | Respuesta de listado | Describe una colección (`List<CocheResponse>`) |

Ejemplo del controlador:

```java
@RestController
@RequestMapping(CocheController.RUTA_COCHES)
@RequiredArgsConstructor
@Tag(name = TAG_NAME, description = TAG_DESCRIPTION)
public class CocheController {

  @Operation(summary = UPDATE_SUMMARY, description = UPDATE_DESCRIPTION)
  @ApiResponse(responseCode = HTTP_200, description = UPDATE_200,
      content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
          schema = @Schema(implementation = CocheResponse.class)))
  @ApiResponse400
  @ApiResponse404
  @ApiResponse500
  @PutMapping(RUTA_ID)
  public ResponseEntity<CocheResponse> editCoche(
      @Parameter(description = PARAM_ID_DESCRIPTION, example = PARAM_ID_EXAMPLE) @PathVariable int id,
      @Valid @RequestBody CocheRequest cocheRequest) { ... }
}
```

## 7. Textos de documentación en constantes

Siguiendo el criterio del proyecto (sin literales escritos a mano), **todos los textos de la documentación están en clases de constantes** en el paquete `infrastructure/web/rest/doc`:

| Clase | Contenido |
|---|---|
| `CocheApiDoc` | Textos del controlador: tag, summaries, descriptions, códigos HTTP, mensajes de respuesta, parámetro `id` |
| `CocheSchemaDoc` | Descripciones y ejemplos de los campos de los DTOs |

Las anotaciones de Java solo aceptan **constantes de compilación**, por eso son `public static final` con valor fijo. Las descripciones que mencionan límites se componen por concatenación con las constantes de `CocheLimites` (por ejemplo, `"... entre " + PRECIO_MIN + " y " + PRECIO_MAX`), que sigue siendo una constante de compilación.

Cada descripción de campo es **única y compartida** entre `CocheRequest` y `CocheResponse` (`DESC_MARCA`, `DESC_PRECIO`...), para no mantener dos textos idénticos.

## 8. Anotaciones compuestas para los errores

Los bloques de error `400`, `404` y `500` (todos con `application/problem+json` y el esquema `ProblemDetail`) se repetían en cada método. Se han encapsulado en tres **anotaciones compuestas**:

- `@ApiResponse400`
- `@ApiResponse404`
- `@ApiResponse500`

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ApiResponse(responseCode = HTTP_404, description = RESPONSE_404,
    content = @Content(mediaType = PROBLEM_JSON,
        schema = @Schema(implementation = ProblemDetail.class)))
public @interface ApiResponse404 {
}
```

Con esto, cada método del controlador declara solo su respuesta de éxito más una línea por cada error posible, y la definición de cada error vive en un único sitio.

## 9. DTOs documentados

### Límites compartidos: `CocheLimites`

Una única clase define los límites numéricos. La usan la **validación** (`CocheRequest`) y la **documentación** (`CocheSchemaDoc`), de forma que si cambia un límite, se cambia en un solo lugar.

```java
public final class CocheLimites {
    public static final String PRECIO_MIN = "0";
    public static final String PRECIO_MAX = "1000000";
    public static final String CILINDRADA_MIN = "0";
    public static final String CILINDRADA_MAX = "8";

    public static final long ANIO_MIN = 1900;
    public static final long CV_MIN = 1;
    public static final long CV_MAX = 2000;
    public static final long STOCK_MIN = 0;
}
```

Los límites decimales están como `String` porque `@DecimalMin` y `@DecimalMax` los reciben así. Estas anotaciones sustituyen a `@Min`/`@Max` en `precio` y `cilindrada`, ya que Bean Validation no garantiza su soporte para tipos `double`.

### `CocheRequest`

Anotado con `@Schema` a nivel de record y de cada campo (descripción, ejemplo y si es obligatorio). Los valores `minimum` y `maximum` los deduce SpringDoc de las anotaciones de validación, por lo que no se repiten en `@Schema`.

| Campo | Tipo | Obligatorio | Restricción | Ejemplo |
|---|---|---|---|---|
| `marca` | string | Sí | No vacío | Toyota |
| `modelo` | string | Sí | No vacío | Corolla |
| `foto` | string \| null | No | URL http/https | https://cdn.ejemplo.es/coches/corolla.jpg |
| `precio` | number | Sí | 0 – 1.000.000 | 24900.0 |
| `anio` | integer | Sí | ≥ 1900 y no futuro | 2021 |
| `combustion` | enum | Sí | `GASOLINA`, `DIESEL`, `HIBRIDO`, `ELECTRICO`, `GLP`, `GNC` | GASOLINA |
| `transmision` | enum | Sí | `MANUAL`, `AUTOMATICA` (eléctrico solo automática) | AUTOMATICA |
| `traccion` | enum | Sí | `DELANTERA`, `TRASERA`, `TOTAL` | DELANTERA |
| `tipoCarroceria` | enum | Sí | `SEDAN`, `SUV`, `COUPE`, `FAMILIAR`, `COMPACTO`, `MONOVOLUMEN`, `CABRIO` | COMPACTO |
| `color` | string | Sí | No vacío | Rojo |
| `cilindrada` | number | Sí | 0 – 8 (0 en eléctricos, > 0 en el resto) | 1.8 |
| `cv` | integer | Sí | 1 – 2000 | 140 |
| `stock` | integer | Sí | ≥ 0 | 5 |

Además, la anotación `@CocheCoherente` valida la coherencia entre campos (por ejemplo, un eléctrico no puede ser manual ni tener cilindrada, y la potencia no puede superar 250 CV por litro salvo en híbridos).

### `CocheResponse`

Incluye los mismos campos más `id` y `etiquetaAmbiental`, ambos marcados como `READ_ONLY` porque los calcula o asigna el servidor.

| Campo | Descripción |
|---|---|
| `id` | Identificador único (solo lectura) |
| `etiquetaAmbiental` | `CERO`, `ECO`, `C`, `B` o `SIN_ETIQUETA`, calculada a partir del combustible y el año (solo lectura) |

## 10. Buena práctica: la documentación solo en adaptadores

Las anotaciones de Swagger/OpenAPI están **únicamente** en:

- El controlador (`CocheController`).
- Los DTOs de la API (`CocheRequest`, `CocheResponse`).
- Las clases de apoyo de la capa de infraestructura (`doc/`, `OpenApiConfig`).

El dominio (`Coche`, enums, repositorios) y los casos de uso **no dependen de Swagger/OpenAPI**. El núcleo de negocio permanece independiente del mecanismo de documentación.

## 11. SpringDoc frente a Spring REST Docs

| Aspecto | SpringDoc (OpenAPI + Swagger UI) | Spring REST Docs |
|---|---|---|
| Origen | Anotaciones y estructura del código en ejecución | Tests que ejecutan peticiones reales |
| Sincronización con el comportamiento | Puede desviarse si no se actualizan las anotaciones | Garantizada por el test |
| Impacto en el código de producción | Requiere anotaciones | Ninguno |
| Interfaz interactiva | Sí (Swagger UI) | No (HTML estático con Asciidoctor) |
| Coste inicial | Bajo | Medio-alto |
| Ideal para | Prototipado, APIs internas, exploración | APIs públicas o críticas |

**Elección:** se ha usado **SpringDoc**, por su rapidez de adopción, la interfaz interactiva y porque genera un contrato OpenAPI estándar. Ambas opciones no son excluyentes: en proyectos serios se combinan SpringDoc para desarrollo y Spring REST Docs para la documentación publicada.

## 12. Estructura final

```
coche/infrastructure/
├── config/
│   ├── CocheConfig.java
│   └── OpenApiConfig.java
├── mapper/
│   └── CocheMapper.java
└── web/
    ├── rest/
    │   ├── controller/
    │   │   └── CocheController.java
    │   ├── doc/
    │   │   ├── CocheApiDoc.java        (textos del controlador)
    │   │   ├── CocheSchemaDoc.java     (textos y ejemplos de los DTOs)
    │   │   ├── ApiResponse400.java     (anotación compuesta)
    │   │   ├── ApiResponse404.java     (anotación compuesta)
    │   │   └── ApiResponse500.java     (anotación compuesta)
    │   └── dto/
    │       ├── CocheLimites.java       (límites compartidos)
    │       ├── CocheRequest.java
    │       └── CocheResponse.java
    └── validation/
        ├── CocheCoherente.java
        └── CocheCoherenteValidator.java
```

## 13. Decisiones y puntos a tener en cuenta

**Incidencias detectadas en el material de la práctica:**

- Las propiedades `springdoc.info.title` y `springdoc.info.version` no existen; se usa un bean `OpenAPI`.
- Se indica que el ecosistema Spring Boot usa OpenAPI 3.0, pero SpringDoc genera por defecto la **3.1**, como muestra la propia captura de Swagger UI.
- La ruta `/v3/api-docs` de "Configuración mínima" deja de funcionar al cambiarla a `/api-docs`.
- La URI base aparece como `/api/v1/pokemon` (singular) en una tabla y `/api/v1/pokemons` en la captura; en este proyecto se usa `/api/v1/coches` de forma coherente.
- El ejemplo de REST Docs mezcla `Task` y `Pokemon`, y no es código directamente funcional.
- El `@ResponseBody` del ejemplo de `@Operation` es redundante con `@RestController`.
- `@Min`/`@Max` sobre `double` no es lo recomendado; se usa `@DecimalMin`/`@DecimalMax`.

**Decisiones de diseño:**

- Todos los textos de la documentación están en constantes, sin literales en las anotaciones.
- Las respuestas de error se centralizan en anotaciones compuestas para evitar repetición.
- Los límites numéricos tienen una sola fuente (`CocheLimites`).
- La versión de la API sale del `pom.xml`, sin duplicarla.

**Pendiente de verificar:** la versión `3.2.0` de SpringDoc es la indicada en el material de la práctica; conviene comprobar en Maven Central que existe antes de entregar.