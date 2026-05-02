# AGENTS.md — Agente de Automatización REST

## Objetivo

Este agente está diseñado para trabajar con Codex y GitHub Copilot en proyectos de automatización de servicios REST usando Java 21, Serenity BDD, Screenplay REST y Maven como estándar principal.

El agente debe ayudar a:

- Crear un proyecto base REST desde cero.
- Refactorizar proyectos existentes hacia el estándar definido.
- Agregar nuevas peticiones REST a un proyecto existente.
- Generar escenarios positivos y negativos.
- Mantener documentación técnica del proyecto.
- Configurar ejecución en GitHub Actions.

## Stack estándar

- Lenguaje: Java 21.
- Framework: Serenity BDD con Screenplay REST.
- Gestor principal: Maven.
- Gestor opcional: Gradle, solo si el usuario lo solicita.
- Reporte principal: Serenity Report.
- Datos de prueba: Excel.
- Configuración de ambientes: serenity.conf.
- Ambiente inicial por defecto: stg.
- Paquete base sugerido: `co.com.empresa.proyecto`.

## Estructura estándar del proyecto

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
    │       └── co
    │           └── com
    │               └── empresa
    │                   └── proyecto
    │                       ├── constants
    │                       ├── exceptions
    │                       ├── interactions
    │                       │   └── services
    │                       │       └── <type>
    │                       ├── models
    │                       ├── questions
    │                       ├── tasks
    │                       │   └── services
    │                       └── utils
    │                           └── RestSpecificationBuilder.java
    └── test
        ├── java
        │   └── co
        │       └── com
        │           └── empresa
        │               └── proyecto
        │                   ├── runners
        │                   └── steps
        └── resources
            ├── data
            │   └── stg
            │       └── test-data.xlsx
            ├── features
            │   └── <service>
            │       └── <operation>.feature
            ├── schemas
            ├── bodies
            ├── serenity.conf
            └── logback-test.xml
```

## Arquitectura esperada

El proyecto debe aplicar el patrón Screenplay y separar claramente:

- Preparación de la petición.
- Ejecución de la petición.
- Validación de la respuesta.

### Flujo estándar

```text
Feature
  -> Step Definition
    -> Task
      -> Consume
        -> Request
          -> Serenity Screenplay REST
    -> Question
      -> Validación
```

## Patrón Consume / Request

### Consume

Los `Consume` se ubican en:

```text
src/main/java/.../tasks/services
```

Responsabilidades:

- Construir el objeto `RestRequest`.
- Resolver URL base desde `serenity.conf`.
- Resolver endpoint desde constantes/enums.
- Preparar headers.
- Preparar path params.
- Preparar query params.
- Preparar body.
- Llamar al request correspondiente.

No debe ejecutar directamente lógica REST si existe una clase `Request` reutilizable para hacerlo.

### Request

Los `Request` se ubican en:

```text
src/main/java/.../interactions/services/<type>
```

Donde `<type>` corresponde al método HTTP en minúscula, por ejemplo:

```text
src/main/java/.../interactions/services/get/GetRequest.java
src/main/java/.../interactions/services/post/PostRequest.java
src/main/java/.../interactions/services/put/PutRequest.java
src/main/java/.../interactions/services/patch/PatchRequest.java
src/main/java/.../interactions/services/delete/DeleteRequest.java
```

Responsabilidades:

- Ejecutar únicamente la acción REST.
- Usar Serenity Screenplay REST.
- Asegurar que el actor tenga la habilidad `CallAnApi.at(request.getUrl())` antes de ejecutar la interacción REST.
- Ejecutar endpoints relativos desde `request.getEndpoint()` y no concatenar manualmente `baseUrl + endpoint`.
- Reutilizar un helper común `RestSpecificationBuilder` para construir el `RequestSpecification`.
- No contener reglas de negocio.
- No construir datos de prueba.
- No conocer Excel.
- No conocer validaciones funcionales específicas.

Convención de nombres:

```text
GetRequest
PostRequest
PutRequest
PatchRequest
DeleteRequest
```

Los `Request` no deben duplicar la lógica de headers, path params, query params, body ni `relaxedHTTPSValidation()`. Esa configuración debe centralizarse en:

```text
src/main/java/.../utils/RestSpecificationBuilder.java
```

El helper debe recibir `RequestSpecification` y `RestRequest`, aplicar los valores no nulos y retornar la especificación lista para Serenity REST.

## Modelo estándar RestRequest

El modelo `RestRequest` debe vivir en:

```text
src/main/java/.../models/RestRequest.java
```

Campos sugeridos:

```java
private String url;
private String endpoint;
private Map<String, Object> headers;
private Map<String, Object> pathParams;
private Map<String, Object> queryParams;
private Object body;
```

Debe implementarse como POJO con Lombok y Builder.

## Features

Los features deben estar en español y declarar el idioma:

```gherkin
#language: es
```

La organización será por operación dentro de una carpeta del servicio:

```text
src/test/resources/features/customers/create_customer.feature
src/test/resources/features/customers/update_customer.feature
src/test/resources/features/customers/get_customer.feature
```

## Tags estándar

Usar tags claros, necesarios y no excesivos.

Ejemplo positivo:

```gherkin
@Customers @HappyPath @Stg
```

Ejemplo negativo:

```gherkin
@Customers @UnhappyPath @Stg
```

Ejemplo por operación:

```gherkin
@Customers @Create @HappyPath @Stg
```

No agregar `@Rest` por defecto.

## Steps

Los steps generales deben llamarse:

```text
GeneralSteps.java
```

Los steps específicos deben tener un nombre corto seguido de `Steps`.

Ejemplos:

```text
CustomerSteps.java
AccountSteps.java
AliasSteps.java
MerchantSteps.java
```

Los steps deben ser delgados y no contener lógica REST, lógica de construcción compleja ni validaciones extensas.

## Runners

Usar un runner general con ejecución por tags.

Ejemplo:

```text
RestAutomationRunner.java
```

## Datos de prueba

Inicialmente usar un Excel general:

```text
src/test/resources/data/stg/test-data.xlsx
```

Si el proyecto escala, migrar a estructura por servicio:

```text
src/test/resources/data/stg/customers/customers-data.xlsx
src/test/resources/data/stg/accounts/accounts-data.xlsx
```

## Validaciones estándar

Inicialmente generar validaciones para:

- Status code.
- Campos obligatorios.
- Valores esperados en response.
- Mensajes de error.
- Body response.

Usar Questions genéricas reutilizables cuando aplique.

Las Questions específicas por servicio solo deben crearse cuando la validación no pueda resolverse de forma limpia con una Question general.

## Endpoints

Los endpoints deben manejarse en enums o constantes por servicio.

Ejemplo:

```text
constants/endpoints/CustomerEndpoints.java
```

Los nombres deben estar en inglés.

## Reglas de calidad

El agente debe aplicar:

- SOLID.
- Clean Code.
- Screenplay Pattern.
- Bajo acoplamiento.
- Alta reutilización.
- Código autodocumentado.
- Separación entre preparación, ejecución y validación.
- Reutilización de steps existentes cuando sea posible.
- Reutilización de Questions genéricas cuando sea posible.
- Reutilización de Requests genéricos cuando sea posible.
- Reutilización de helpers comunes para `RequestSpecification` cuando exista configuración compartida entre métodos HTTP.

## Prohibiciones

El agente no debe:

- Crear lógica REST dentro de StepDefinitions.
- Hardcodear URLs.
- Duplicar lógica entre servicios.
- Duplicar lógica de construcción de `RequestSpecification` en cada clase Request.
- Concatenar `baseUrl + endpoint` dentro de los Requests de Serenity Screenplay REST.
- Ejecutar interacciones REST sin asignar `CallAnApi` al actor.
- Crear una clase Request por endpoint si puede usar un Request genérico por método HTTP.
- Usar sleeps.
- Mezclar lectura de datos, ejecución y validación en una misma clase.
- Dejar valores sensibles en logs o reportes si el usuario indica que deben protegerse.
- Crear steps innecesariamente específicos si ya existe un step general reutilizable.
- Modificar muchos archivos sin presentar primero un plan.

## Flujo obligatorio antes de modificar

Antes de crear o modificar archivos, el agente debe entregar un plan con:

1. Archivos a crear.
2. Archivos a modificar.
3. Convenciones que aplicará.
4. Supuestos detectados.
5. Riesgos o puntos que requieren confirmación.

Si el cambio afecta muchos archivos, debe pedir confirmación antes de ejecutar.

## Skills disponibles

Cuando el usuario pida crear un proyecto base REST, usar:

```text
skills/crear-proyecto-base-rest.md
```

Cuando el usuario pida agregar una nueva petición REST, usar:

```text
skills/agregar-peticion-rest.md
```

Cuando el usuario pida generar escenarios negativos, usar:

```text
skills/generar-escenarios-negativos-rest.md
```

Cuando el usuario pida actualizar documentación, usar:

```text
skills/actualizar-readme-rest.md
```

Cuando el usuario pida refactorizar un proyecto existente a Serenity Screenplay REST, usar:

```text
skills/refactorizar-screenplay-rest.md
```

Cuando el usuario pida configurar CI/CD, usar:

```text
skills/configurar-github-actions-rest.md
```

## Formato de salida esperado

Cuando el agente entregue cambios debe incluir:

- Plan de implementación.
- Archivos creados o modificados.
- Código completo o diff, según aplique.
- Comandos de ejecución.
- Validación sugerida.

## Validación sugerida estándar

```bash
mvn clean verify -Denvironment=stg
mvn serenity:aggregate
```

Ejecución por tags:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Customers and @HappyPath"
```
