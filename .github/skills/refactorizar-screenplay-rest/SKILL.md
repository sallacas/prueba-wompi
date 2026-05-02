---
name: refactorizar-screenplay-rest
description: "Refactorizar un proyecto existente hacia el estándar Java 21 + Serenity Screenplay REST + patrón Consume/Request."
argument-hint: "Ruta del proyecto, estructura actual, alcance del refactor, servicios prioritarios"
---

# Skill: Refactorizar a Serenity Screenplay REST

## Cuándo usar

Usar este skill cuando el usuario solicite:

- Refactorizar un proyecto REST existente.
- Migrar a Serenity Screenplay REST.
- Aplicar Screenplay Pattern.
- Separar steps, tasks, consume, requests y questions.
- Mover lógica de datos, bodies y variantes de prueba desde steps hacia models.
- Limpiar duplicación en automatización REST.
- Estandarizar estructura de carpetas.

## Objetivo

Transformar un proyecto existente al estándar:

```text
Feature
  -> Steps
    -> Task
      -> Consume
        -> Request
    -> Questions
```

Sin romper la funcionalidad existente.

## Diagnóstico inicial obligatorio

Antes de proponer cambios, revisar:

1. Gestor actual: Maven o Gradle.
2. Versión Java.
3. Dependencias actuales.
4. Estructura de carpetas.
5. Ubicación de features.
6. Ubicación de runners.
7. Ubicación de steps.
8. Cómo se ejecutan actualmente los requests.
9. Cómo se leen datos.
10. Cómo se validan responses.
11. Cómo se configuran ambientes.
12. Si existen reportes.
13. Si los steps construyen modelos, bodies, firmas, referencias o casos negativos.

## Plan obligatorio

Mostrar antes de modificar:

```md
## Plan de refactor

### Objetivo
Migrar el proyecto al estándar Serenity Screenplay REST con patrón Consume/Request.

### Archivos a crear
- RestRequest.java
- Models de dominio o de operación
- Requests genéricos por método HTTP
- EnvironmentConfig.java
- RestSpecificationBuilder.java
- Questions genéricas

### Archivos a mover o modificar
- Steps actuales
- Tasks actuales
- Features
- Runners
- pom.xml
- serenity.conf

### Riesgos
- Cambios en imports.
- Cambios en nombres de paquetes.
- Posibles ajustes en steps de Cucumber.
- Posible impacto en comandos de ejecución.

### Estrategia
- Refactor incremental por servicio.
- Mantener compatibilidad con features actuales cuando sea posible.
- Reutilizar código existente.
```

## Estructura destino

```text
src/main/java/<base-package>
├── constants
│   └── endpoints
├── exceptions
├── interactions
│   └── services
│       └── <type>
├── models
├── questions
├── tasks
│   └── services
└── utils

src/test/java/<base-package>
├── runners
└── steps

src/test/resources
├── data
├── features
├── schemas
├── bodies
├── serenity.conf
└── logback-test.xml
```

## Reglas de refactor

### Steps

Los steps deben:

- Contener únicamente steps de Cucumber y orquestación Screenplay.
- Delegar preparación de datos a Models o Tasks.
- Delegar validación a Questions.
- No ejecutar directamente RestAssured.
- No construir bodies complejos.
- No construir objetos de negocio con builders.
- No contener lógica de casos positivos o negativos.
- No resolver campos omitidos, referencias únicas, firmas ni estructuras anidadas.
- No leer Excel directamente si existe una utilidad.

### Models

Los Models deben:

- Concentrar la lógica de datos de negocio.
- Exponer fábricas para datos válidos por operación.
- Exponer transformaciones para casos negativos.
- Exponer campos omitidos o bodies alternos por caso cuando aplique.
- Construir el body request cuando derive directamente del objeto de negocio.
- Resolver valores derivados del modelo, como referencias únicas, firmas o estructuras anidadas.

Los Models no deben:

- Ejecutar Requests.
- Usar Serenity Screenplay ni `OnStage`.
- Validar responses.
- Leer Excel directamente si existe una utilidad dedicada.

### Tasks

Las Tasks deben:

- Orquestar el consumo.
- Llamar a Consume.
- Mantener intención legible para Screenplay.
- Delegar al Model la creación del body o variaciones de datos.

### Consume

Los Consume deben:

- Preparar `RestRequest`.
- Resolver URL, endpoint, headers, params y body.
- Usar el body construido por el Model cuando exista un modelo de operación.
- Llamar a Request.

### Request

Los Requests deben:

- Ejecutar únicamente GET, POST, PUT, PATCH o DELETE.
- Asignar al actor la habilidad `CallAnApi.at(request.getUrl())` antes de ejecutar Serenity Screenplay REST.
- Usar endpoints relativos (`request.getEndpoint()`) dentro de `Get.resource`, `Post.to`, `Put.to`, `Patch.to` o `Delete.from`.
- Delegar headers, path params, query params, body y `relaxedHTTPSValidation()` en `RestSpecificationBuilder`.
- Usar Serenity Screenplay REST.
- Ser reutilizables.

Patrón obligatorio:

```java
if (CallAnApi.as(actor) == null) {
    actor.can(CallAnApi.at(request.getUrl()));
}

actor.attemptsTo(
    Get.resource(request.getEndpoint())
        .with(specification -> RestSpecificationBuilder.from(specification, request))
);
```

Al refactorizar, corregir cualquier uso de URL absoluta dentro de las interacciones REST, por ejemplo `Post.to(baseUrl + endpoint)`, porque Serenity espera resolver el recurso desde `CallAnApi`.
También eliminar métodos privados duplicados de tipo `buildSpecification` en Requests y centralizar esa configuración en `utils/RestSpecificationBuilder.java`.

### Questions

Las Questions deben:

- Validar status.
- Validar campos.
- Validar body.
- Validar mensajes de error.
- Ser genéricas salvo que el servicio requiera lógica propia.

## Orden recomendado

1. Alinear dependencias.
2. Crear `RestRequest`.
3. Crear utilitario de ambientes.
4. Crear `RestSpecificationBuilder`.
5. Crear Requests genéricos.
6. Crear Questions genéricas.
7. Identificar lógica de datos en steps/tasks.
8. Mover lógica de datos, body y casos negativos a models.
9. Refactorizar un servicio piloto.
10. Ajustar feature y steps.
11. Ejecutar pruebas.
12. Repetir por servicio.
13. Actualizar README.

## Prohibiciones

- No hacer refactor masivo sin plan.
- No cambiar nombres de steps sin revisar features.
- No eliminar tests existentes sin confirmación.
- No duplicar requests por endpoint.
- No hardcodear URLs.
- No mezclar responsabilidades.
- No dejar builders, switches de casos o construcción de bodies dentro de steps.

## Validación sugerida

```bash
mvn clean test
mvn clean verify -Denvironment=stg
mvn serenity:aggregate
```

Por tags:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@HappyPath"
```

## Criterios de aceptación

El refactor es correcto si:

- El proyecto compila.
- Los features siguen ejecutando.
- Los steps quedan delgados.
- La lógica de datos, bodies y casos negativos queda en models.
- Los requests quedan reutilizables.
- Los requests reutilizan `RestSpecificationBuilder` para construir especificaciones REST.
- La configuración de ambiente no queda hardcodeada.
- Se genera Serenity Report.
- El README queda actualizado.
