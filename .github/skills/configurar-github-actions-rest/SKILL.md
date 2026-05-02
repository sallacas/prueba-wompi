---
name: configurar-github-actions-rest
description: "Configurar GitHub Actions para ejecutar pruebas REST con Java 21, Maven, Serenity Report, ambiente y tags parametrizables."
argument-hint: "Ambientes disponibles, tags por defecto, versión Java, publicación de reportes"
---

# Skill: Configurar GitHub Actions REST

## Cuándo usar

Usar este skill cuando el usuario solicite:

- Crear pipeline en GitHub Actions.
- Ejecutar pruebas REST en CI.
- Parametrizar ambiente y tags.
- Publicar Serenity Report como artefacto.
- Automatizar ejecución Maven.

## Objetivo

Crear un workflow para ejecutar el proyecto REST con:

- Java 21.
- Maven.
- Serenity BDD.
- Ambiente configurable.
- Tags configurables.
- Publicación de reportes como artefacto.

## Preguntas previas

Identificar o preguntar:

1. Rama principal. Ejemplo: `main`, `master`, `develop`.
2. Ambiente por defecto. Por defecto: `stg`.
3. Tags por defecto. Ejemplo: `@HappyPath`.
4. Si se ejecutará por push, pull request o manual.
5. Si se requiere cache de Maven.
6. Si se publicará Serenity Report como artifact.

## Plan obligatorio

```md
## Plan GitHub Actions

### Archivo a crear
- .github/workflows/rest-automation.yml

### Características
- Java 21
- Maven cache
- workflow_dispatch con environment y tags
- Ejecución mvn clean verify
- Generación Serenity Report
- Publicación de target/site/serenity

### Supuestos
- El proyecto usa Maven.
- El reporte se genera en target/site/serenity.
- El ambiente por defecto es stg.
```

## Workflow recomendado

```yaml
name: REST Automation Tests

on:
  workflow_dispatch:
    inputs:
      environment:
        description: "Execution environment"
        required: true
        default: "stg"
      tags:
        description: "Cucumber tags"
        required: false
        default: "@HappyPath"
  pull_request:
    branches:
      - main
      - develop

jobs:
  rest-automation:
    name: Run REST Automation
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up Java 21
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "21"
          cache: maven

      - name: Run tests
        run: |
          mvn clean verify -Denvironment=${{ github.event.inputs.environment || 'stg' }} -Dcucumber.filter.tags="${{ github.event.inputs.tags || '@HappyPath' }}"

      - name: Generate Serenity aggregate report
        if: always()
        run: |
          mvn serenity:aggregate

      - name: Upload Serenity Report
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: serenity-report
          path: target/site/serenity
```

## Reglas

- No hardcodear ambientes distintos a default.
- Permitir ejecución manual.
- Permitir tags configurables.
- Publicar reportes aunque fallen las pruebas.
- Usar Java 21.
- Usar cache Maven.
- Mantener workflow simple y fácil de extender.

## Validación sugerida

Después de crear el workflow:

1. Ejecutar localmente:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@HappyPath"
mvn serenity:aggregate
```

2. Ejecutar manualmente desde GitHub Actions usando:

```text
environment = stg
tags = @HappyPath
```

## Criterios de aceptación

El workflow es correcto si:

- Se ejecuta manualmente.
- Permite seleccionar ambiente.
- Permite seleccionar tags.
- Usa Java 21.
- Ejecuta Maven.
- Genera Serenity Report.
- Publica el reporte como artefacto.
