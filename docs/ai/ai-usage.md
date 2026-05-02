# Uso de agentes y skills

Este proyecto incluye instrucciones para trabajar con agentes de IA en automatizacion REST. El archivo `AGENTS.md` define las reglas base del agente y la carpeta `skills/` contiene flujos especializados para tareas frecuentes.

## Flujo general de agentes y skills

```mermaid
flowchart TD
    A["Solicitud del usuario"] --> B["Codex / Copilot lee contexto del proyecto"]
    B --> C["AGENTS.md<br/>reglas, stack, arquitectura y prohibiciones"]
    C --> D{"Tipo de solicitud"}
    D -->|"Crear proyecto base"| E["skills/crear-proyecto-base-rest.md"]
    D -->|"Agregar peticion REST"| F["skills/agregar-peticion-rest.md"]
    D -->|"Generar negativos"| G["skills/generar-escenarios-negativos-rest.md"]
    D -->|"Actualizar documentacion"| H["skills/actualizar-readme-rest.md"]
    D -->|"Refactorizar"| I["skills/refactorizar-screenplay-rest.md"]
    D -->|"Configurar CI/CD"| J["skills/configurar-github-actions-rest.md"]
    E --> K["Plan obligatorio antes de modificar"]
    F --> K
    G --> K
    H --> K
    I --> K
    J --> K
    K --> L["Inspeccion del proyecto real<br/>pom.xml, serenity.conf, features, steps, tasks, requests"]
    L --> M["Cambios controlados<br/>codigo, docs o pipeline"]
    M --> N["Validacion sugerida<br/>mvn clean verify, tags, Serenity Report"]
    N --> O["Resumen de archivos y comandos"]
```

## Rol de AGENTS.md

`AGENTS.md` funciona como contrato de trabajo para el agente. Define:

- Stack estandar: Java 21, Maven, Serenity BDD, Screenplay REST.
- Arquitectura esperada: Feature -> Steps -> Task -> Request -> Question.
- Patron `Consume / Request` aplicado en este proyecto como Tasks de servicio + Requests genericos.
- Reglas de calidad y prohibiciones.
- Flujo obligatorio antes de modificar archivos.
- Skills disponibles y cuando usarlas.

## Skills disponibles en este repositorio

```mermaid
mindmap
  root((skills))
    crear-proyecto-base-rest
      Proyecto Java 21
      Serenity BDD
      Screenplay REST
      Maven
    agregar-peticion-rest
      Feature
      Step
      Task
      Request reutilizable
      Question
    generar-escenarios-negativos-rest
      Casos invalidos
      Scenario Outline
      Mensajes esperados
    actualizar-readme-rest
      README
      Arquitectura
      Ejecucion
      Reportes
      CI/CD
    refactorizar-screenplay-rest
      Separacion de capas
      Requests genericos
      RestSpecificationBuilder
    configurar-github-actions-rest
      Java 21
      Maven
      Tags
      Serenity Report
```

## Como decide el agente que skill usar

```mermaid
flowchart LR
    A["El usuario pide una tarea"] --> B{"Hay una skill exacta?"}
    B -->|"Si"| C["Leer la skill correspondiente"]
    B -->|"No"| D["Usar AGENTS.md y patrones del repo"]
    C --> E["Revisar estructura real del proyecto"]
    D --> E
    E --> F{"El cambio afecta muchos archivos?"}
    F -->|"Si"| G["Presentar plan y pedir confirmacion"]
    F -->|"No"| H["Presentar plan y avanzar con alcance acotado"]
    G --> I["Modificar archivos aprobados"]
    H --> I
    I --> J["Validar o sugerir validacion"]
```

## Ejemplo: solicitud para documentar flujos

Solicitud:

```text
Crea la documentacion de los flujos que tenemos, como funciona el framework,
la arquitectura y usa de ejemplo los flujos que ya tenemos integrados.
```

Skill usada:

```text
skills/actualizar-readme-rest.md
```

Flujo aplicado:

```mermaid
sequenceDiagram
    autonumber
    participant Usuario
    participant Agente as Codex
    participant Agents as AGENTS.md
    participant Skill as actualizar-readme-rest.md
    participant Repo as Proyecto Wompi
    participant Docs as README y docs

    Usuario->>Agente: Solicita documentar flujos y arquitectura
    Agente->>Agents: Revisa reglas del proyecto
    Agente->>Skill: Usa skill de actualizacion documental
    Skill-->>Agente: Indica revisar README, pom, serenity.conf, features, runners y workflows
    Agente->>Repo: Inspecciona estructura real y flujos implementados
    Agente->>Usuario: Presenta plan antes de modificar
    Usuario-->>Agente: Confirma alcance
    Agente->>Docs: Crea o actualiza documentacion
    Agente->>Repo: Revisa diff y formato
    Agente->>Usuario: Entrega resumen y validacion sugerida
```

## Buenas practicas al pedir cambios al agente

- Indicar el objetivo funcional, no solo el archivo a tocar.
- Mencionar el servicio, endpoint o flujo si aplica.
- Pedir reutilizar steps, requests y questions existentes.
- Confirmar ambiente y tags cuando se trate de ejecucion.
- Evitar pedir cambios amplios sin permitir una fase de plan.

## Validaciones recomendadas despues de cambios

Para cambios de documentacion:

```bash
git diff --check
```

Para cambios de automatizacion:

```bash
mvn clean verify -Denvironment=stg
```

Para ejecutar por tags:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Wompi and @HappyPath"
```
