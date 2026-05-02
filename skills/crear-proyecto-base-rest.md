---
name: crear-proyecto-base-rest
description: "Crear un proyecto base de automatización REST con Java 21, Serenity BDD, Screenplay REST, Maven, patrón Consume/Request, datos Excel y Serenity Report."
argument-hint: "Nombre del proyecto, paquete base, ambiente inicial, servicio demo opcional"
---

# Skill: Crear proyecto base REST

## Cuándo usar

Usar este skill cuando el usuario solicite:

- Crear un proyecto REST desde cero.
- Generar una plantilla base para automatización de APIs.
- Estandarizar un proyecto base con Serenity Screenplay REST.
- Crear estructura inicial para pruebas REST automatizadas.

## Objetivo

Crear un proyecto base llamado por defecto `api-rest-automation`, usando:

- Java 21.
- Maven como gestor principal.
- Serenity BDD.
- Serenity Screenplay REST.
- Cucumber.
- Lombok.
- AssertJ.
- Apache POI.
- JSON Schema Validator.
- serenity.conf para ambientes.
- Serenity Report.
- GitHub Actions opcional.

## Preguntas previas obligatorias

Antes de generar archivos, preguntar si no se conoce:

1. Nombre del proyecto. Por defecto: `api-rest-automation`.
2. Paquete base. Por defecto: `co.com.empresa.proyecto`.
3. Ambiente inicial. Por defecto: `stg`.
4. URL base del ambiente.
5. Si se requiere servicio demo.
6. Si se usará Maven o Gradle. Por defecto: Maven.

## Plan obligatorio antes de crear

Antes de escribir archivos, mostrar:

```md
## Plan de implementación

### Archivos a crear
- pom.xml
- README.md
- src/main/java/.../models/RestRequest.java
- src/main/java/.../utils/EnvironmentConfig.java
- src/main/java/.../utils/RestSpecificationBuilder.java
- src/main/java/.../interactions/services/get/GetRequest.java
- src/main/java/.../tasks/services/ConsumeDemoGet.java
- src/main/java/.../questions/ResponseStatusCode.java
- src/main/java/.../questions/ResponseField.java
- src/test/java/.../runners/TestRunner.java
- src/test/java/.../steps/GeneralSteps.java
- src/test/resources/features/demo/get_demo.feature
- src/test/resources/serenity.conf
- src/test/resources/logback-test.xml
- src/test/resources/data/stg/test-data.xlsx
- .github/workflows/rest-automation.yml

### Supuestos
- Se usará Maven.
- Se usará Serenity Screenplay REST.
- El ambiente inicial será stg.

### Confirmación
¿Confirmas que genere esta estructura?
```

## Estructura a crear

```text
api-rest-automation
├── pom.xml
├── README.md
├── AGENTS.md
├── .github
│   └── workflows
│       └── rest-automation.yml
└── src
    ├── main
    │   └── java
    │       └── co/com/empresa/proyecto
    │           ├── constants
    │           │   └── endpoints
    │           ├── exceptions
    │           ├── interactions
    │           │   └── services
    │           │       ├── get
    │           │       └── post
    │           ├── models
    │           ├── questions
    │           ├── tasks
    │           │   └── services
    │           └── utils
    └── test
        ├── java
        │   └── co/com/empresa/proyecto
        │       ├── runners
        │       └── steps
        └── resources
            ├── bodies
            ├── data
            │   └── stg
            ├── features
            │   └── demo
            ├── schemas
            ├── serenity.conf
            └── logback-test.xml
```

## Dependencias Maven mínimas

Incluir dependencias para:

- serenity-core.
- serenity-cucumber.
- serenity-screenplay.
- serenity-screenplay-rest.
- serenity-rest-assured.
- lombok.
- assertj-core.
- json-schema-validator.
- apache-poi.
- apache-poi-ooxml.
- logback-classic.

Usar versiones compatibles entre Serenity y Cucumber.

## serenity.conf

Crear configuración inicial:

```hocon
environments {
  stg {
    base.url = "https://example.com"
  }
}
```

Permitir ejecución con:

```bash
mvn clean verify -Denvironment=stg
```

## Modelo RestRequest

Crear POJO con Lombok y Builder:

```java
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestRequest {
    private String url;
    private String endpoint;
    private Map<String, Object> headers;
    private Map<String, Object> pathParams;
    private Map<String, Object> queryParams;
    private Object body;
}
```

## Modelos de dominio

Cuando la petición requiera datos de negocio o body request, crear modelos en:

```text
src/main/java/.../models
```

Los modelos deben concentrar la lógica de sus propios datos:

- Fábricas para datos válidos por operación, por ejemplo `validCreateCustomer(...)`.
- Variantes para casos negativos, por ejemplo `withInvalidCase(caseId)`.
- Campos omitidos por caso, por ejemplo `omittedFieldsFor(caseId)`.
- Construcción del body request, por ejemplo `toCreateCustomerBody(...)`.
- Resolución de valores derivados del modelo, como referencias únicas, firmas o estructuras anidadas.

Los modelos no deben ejecutar peticiones REST, leer Excel, validar responses ni conocer Serenity Screenplay.

## Requests base

Crear clases genéricas por método HTTP:

```text
GetRequest
PostRequest
PutRequest
PatchRequest
DeleteRequest
```

Ubicación:

```text
src/main/java/.../interactions/services/<type>
```

Donde `<type>` corresponde al método HTTP en minúscula: `get`, `post`, `put`, `patch` o `delete`.

Cada Request debe:

- Recibir un `RestRequest`.
- Asegurar que el actor tenga la habilidad `CallAnApi.at(request.getUrl())` antes de ejecutar la interacción REST.
- Ejecutar endpoints relativos (`request.getEndpoint()`) y no concatenar manualmente `url + endpoint` en `Get.resource`, `Post.to`, `Put.to`, `Patch.to` o `Delete.from`.
- Delegar la construcción de `RequestSpecification` en `RestSpecificationBuilder`.
- Ejecutar la petición con Serenity Screenplay REST.
- No construir datos.
- No validar reglas de negocio.
- No conocer Excel.
- No hardcodear endpoints.

Ejemplo obligatorio:

```java
if (CallAnApi.as(actor) == null) {
    actor.can(CallAnApi.at(request.getUrl()));
}

actor.attemptsTo(
    Get.resource(request.getEndpoint())
        .with(specification -> RestSpecificationBuilder.from(specification, request))
);
```

Este paso evita el error:

```text
Cannot invoke "net.serenitybdd.screenplay.rest.abilities.CallAnApi.resolve(String)"
```

## Helper RestSpecificationBuilder

Crear un helper común en:

```text
src/main/java/.../utils/RestSpecificationBuilder.java
```

Responsabilidades:

- Recibir `RequestSpecification` y `RestRequest`.
- Aplicar headers si existen.
- Aplicar path params si existen.
- Aplicar query params si existen.
- Aplicar body si existe.
- Retornar `specification.relaxedHTTPSValidation()`.

No duplicar métodos privados `buildSpecification` en cada Request.

## Consume base

Ubicación:

```text
src/main/java/.../tasks/services
```

Responsabilidades:

- Construir `RestRequest`.
- Leer URL base desde `serenity.conf`.
- Usar endpoint desde enum.
- Preparar headers, params y query params.
- Delegar al modelo la construcción del body cuando exista un modelo de dominio.
- Invocar el Request correspondiente.
- No construir datos de negocio ni variantes de prueba dentro del Consume.

## Questions base

Crear Questions genéricas:

```text
ResponseStatusCode
ResponseField
ResponseBody
ResponseErrorMessage
```

Deben servir para múltiples servicios.

## Feature demo

Crear un feature en español:

```gherkin
#language: es

@Demo @Get @HappyPath @Stg
Característica: Consulta demo de servicio REST

  Escenario: Consultar recurso demo exitosamente
    Dado que preparo la petición demo de consulta
    Cuando consumo el servicio demo de consulta
    Entonces debería recibir el código de respuesta 200
```

## Runner general

Crear un runner general:

```text
TestRunner.java
```

Debe permitir ejecución por tags.

## Steps

Crear:

```text
GeneralSteps.java
```

Los steps deben contener únicamente steps: bindings de Cucumber, llamadas a `OnStage`, ejecución de Tasks y validación con Questions.

Los steps no deben:

- Construir bodies.
- Usar builders de modelos para armar datos de negocio.
- Manejar `switch` o `if` de casos positivos/negativos.
- Resolver referencias únicas, firmas o campos omitidos.
- Leer Excel directamente.

Cuando un step necesite preparar datos, debe delegar esa lógica al modelo o a una Task.

## README inicial

Incluir:

- Descripción del proyecto.
- Stack técnico.
- Estructura.
- Configuración de ambientes.
- Ejecución por ambiente.
- Ejecución por tags.
- Reportes.
- Convenciones.
- Flujo Consume/Request.
- Validación sugerida.

## GitHub Actions

Si se crea desde el proyecto base, incluir workflow parametrizable por:

- Ambiente.
- Tags.
- Publicación de Serenity Report como artefacto.

## Validación sugerida

Al finalizar, indicar:

```bash
mvn clean verify -Denvironment=stg
mvn serenity:aggregate
```

Por tags:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Demo and @HappyPath"
```

## Criterios de aceptación

El proyecto base es correcto si:

- Compila con Java 21.
- Ejecuta con Maven.
- Tiene estructura estándar.
- Tiene serenity.conf funcional.
- Tiene runner general.
- Tiene feature demo.
- Tiene Requests genéricos.
- Tiene `RestSpecificationBuilder` reutilizado por los Requests.
- Tiene patrón Consume/Request.
- Tiene lógica de datos y body request concentrada en models.
- Tiene steps delgados, sin construcción de objetos de negocio.
- Tiene Questions reutilizables.
- Genera Serenity Report.
