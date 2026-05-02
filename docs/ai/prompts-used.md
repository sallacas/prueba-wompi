# Prompts sugeridos y usados

Este archivo recopila prompts utiles para trabajar con el agente sobre este proyecto. Sirve como referencia para mantener consistencia al crear flujos, documentar, generar negativos o configurar CI/CD.

## Documentar arquitectura y flujos

Prompt usado:

```text
Crea la documentacion de los flujos que tenemos, como funciona el framework,
la arquitectura y usa de ejemplo los flujos que ya tenemos integrados.
```

Prompt para ampliar con diagramas:

```text
Genera diagramas Mermaid para explicar el flujo desde Gherkin hasta Serenity
Screenplay REST usando un ejemplo implementado. Agrega tambien un diagrama
del flujo de agentes, AGENTS.md y skills. Enlaza la documentacion desde el README.
```

## Agregar una nueva peticion REST

```text
Agrega una nueva peticion REST para el servicio <servicio> y la operacion
<operacion>. Reutiliza el patron del proyecto: feature en espanol, step delgado,
Task en tasks/services, RestRequest, Request generico por metodo HTTP y Questions
existentes cuando aplique. Antes de modificar, presenta el plan.
```

## Generar escenarios negativos

```text
Genera escenarios negativos para <servicio>/<operacion> a partir del body valido
y de las reglas esperadas. Usa Scenario Outline en espanol, tags claros y los
steps generales existentes para status, campos y mensajes.
```

## Refactorizar hacia el patron del proyecto

```text
Refactoriza este flujo para que cumpla el patron del proyecto: los steps no deben
tener logica REST, la Task debe preparar el RestRequest, el Request generico debe
ejecutar el metodo HTTP y RestSpecificationBuilder debe centralizar headers,
params, body y relaxedHTTPSValidation.
```

## Actualizar README

```text
Actualiza el README con la estructura real del proyecto, comandos de ejecucion,
tags disponibles, reportes, arquitectura Screenplay REST, patron Request y flujos
integrados. No inventes comandos ni dependencias.
```

## Configurar GitHub Actions

```text
Configura GitHub Actions para ejecutar la suite REST con Java 21 y Maven.
Debe permitir ambiente y tags parametrizables, ejecutar mvn clean verify y publicar
target/site/serenity como artefacto.
```

## Revisar antes de entregar

```text
Revisa el diff de los cambios, confirma los archivos modificados y dime que comandos
recomiendas ejecutar para validar. Si el cambio es solo documental, no ejecutes la
suite completa salvo que sea necesario.
```
