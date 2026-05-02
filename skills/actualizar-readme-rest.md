---
name: actualizar-readme-rest
description: "Actualizar README.md de proyectos de automatización REST basándose en la estructura real, dependencias, comandos, ambientes y reportes."
argument-hint: "Secciones a priorizar: setup, ejecución, reportes, estructura, arquitectura, CI/CD"
---

# Skill: Actualizar README REST

## Cuándo usar

Usar este skill cuando el usuario solicite:

- Actualizar README.md.
- Documentar un proyecto REST.
- Agregar instrucciones de ejecución.
- Documentar estructura de carpetas.
- Documentar reportes.
- Documentar GitHub Actions.
- Documentar flujo Consume/Request.
- Documentar la separación entre models, tasks, requests, questions y steps.

## Objetivo

Crear o actualizar un README claro, técnico y mantenible para un proyecto de automatización REST con Serenity Screenplay REST.

## Procedimiento

1. Leer README actual si existe.
2. Revisar estructura del proyecto.
3. Identificar gestor: Maven o Gradle.
4. Identificar versión de Java.
5. Identificar dependencias principales.
6. Revisar serenity.conf.
7. Revisar runners.
8. Revisar features.
9. Revisar estructura de datos.
10. Revisar pipeline si existe.
11. Actualizar documentación sin inventar comandos que no existan.

## Plan obligatorio

Antes de modificar:

```md
## Plan de actualización README

### Secciones a crear o actualizar
- Descripción
- Stack técnico
- Estructura del proyecto
- Configuración de ambientes
- Ejecución local
- Ejecución por tags
- Reportes
- Datos de prueba
- Arquitectura Consume/Request
- CI/CD
- Convenciones

### Archivos a revisar
- pom.xml
- serenity.conf
- src/test/resources/features
- src/test/java/.../runners
- .github/workflows
```

## Estructura recomendada del README

```md
# API REST Automation

## Descripción

## Stack técnico

## Arquitectura

## Estructura del proyecto

## Configuración de ambientes

## Datos de prueba

## Ejecución local

## Ejecución por tags

## Reportes

## GitHub Actions

## Convenciones de desarrollo

## Flujo para agregar nuevas peticiones

## Validación sugerida
```

## Contenido mínimo

### Descripción

Explicar que el proyecto automatiza servicios REST usando Java 21, Serenity BDD y Screenplay REST.

### Stack técnico

Incluir:

- Java 21.
- Maven.
- Serenity BDD.
- Screenplay REST.
- Cucumber.
- Lombok.
- AssertJ.
- Apache POI.
- JSON Schema Validator.
- Serenity Report.

### Arquitectura

Documentar:

```text
Feature
  -> Steps
    -> Task
      -> Consume
        -> Request
    -> Question
```

### Estructura

Incluir la estructura real del proyecto.

### Ambientes

Documentar uso de:

```bash
mvn clean verify -Denvironment=stg
```

### Tags

Ejemplo:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Customers and @HappyPath"
```

### Reportes

```bash
mvn serenity:aggregate
```

Indicar ubicación habitual:

```text
target/site/serenity/index.html
```

### Datos

Documentar:

```text
src/test/resources/data/stg/test-data.xlsx
```

### Convenciones

Incluir:

- Features en español con `#language: es`.
- Tags claros y mínimos.
- Steps generales en `GeneralSteps`.
- Steps específicos con nombre corto seguido de `Steps`.
- Steps únicamente con bindings Cucumber, orquestación Screenplay y llamadas a Tasks/Questions.
- Models responsables de construir datos de negocio, bodies, variantes positivas/negativas, campos omitidos y valores derivados.
- Tasks/Consume responsables de preparar `RestRequest` y delegar al model la construcción del body cuando aplique.
- Requests por método HTTP.
- Requests con `CallAnApi.at(baseUrl)` asignado al actor y endpoints relativos en las interacciones REST.
- Helper `RestSpecificationBuilder` en `utils` para evitar duplicar headers, params, body y `relaxedHTTPSValidation()` en cada Request.
- Consume por operación en `tasks/services`.
- Endpoints por servicio.
- Questions genéricas reutilizables.

## Prohibiciones a documentar

- No hardcodear URLs.
- No poner lógica REST en steps.
- No construir bodies ni objetos de negocio en steps.
- No manejar casos positivos/negativos con `switch`, `if` o builders dentro de steps.
- No resolver firmas, referencias únicas, campos omitidos ni estructuras anidadas en steps.
- No duplicar Requests.
- No ejecutar `Get.resource`, `Post.to`, `Put.to`, `Patch.to` o `Delete.from` sin que el actor tenga `CallAnApi`.
- No concatenar manualmente `baseUrl + endpoint` dentro del Request; la base URL debe resolverse con `CallAnApi`.
- No duplicar métodos `buildSpecification` en cada Request; documentar el uso de `RestSpecificationBuilder`.
- No usar sleeps.
- No mezclar lectura de datos, ejecución y validación.

## Validación sugerida

Al finalizar el README, incluir:

```bash
mvn clean verify -Denvironment=stg
mvn serenity:aggregate
```

## Criterios de aceptación

El README es correcto si:

- Refleja la estructura real.
- Tiene comandos ejecutables.
- No documenta herramientas inexistentes.
- Explica el patrón Consume/Request.
- Explica que la lógica de datos y body request vive en models.
- Explica que los steps deben contener únicamente steps y delegar lógica.
- Explica el uso de `CallAnApi` y `RestSpecificationBuilder` en Requests.
- Explica ejecución por ambiente.
- Explica ejecución por tags.
- Explica generación de reportes.
