# Prueba tecnica Wompi - Automatizacion REST

Proyecto de automatizacion funcional para servicios REST de Wompi usando Java 21, Maven, Serenity BDD, Screenplay REST y Cucumber.

El alcance principal es validar una integracion via API para metodos de pago PSE y NEQUI, excluyendo tarjeta de credito segun el reto tecnico.

## Stack tecnico

- Java 21
- Maven
- Serenity BDD 4.2.34
- Serenity Screenplay
- Serenity Screenplay REST
- Serenity Cucumber
- REST Assured
- JUnit 4
- Lombok
- AssertJ
- Apache POI
- JSON Schema Validator
- Logback
- Serenity Report

## Cobertura automatizada

Features actuales:

- Consulta de tokens de aceptacion del comercio.
- Consulta de instituciones financieras PSE.
- Creacion de transaccion PSE exitosa.
- Consulta final de transaccion PSE por id para validar estado aprobado.
- Validaciones negativas del body para creacion de transaccion PSE.
- Creacion de transaccion NEQUI exitosa.
- Validaciones negativas del body para creacion de transaccion NEQUI.

Casos negativos PSE implementados:

- `amount_in_cents_ausente`
- `amount_in_cents_negativo`
- `amount_in_cents_mayor_maximo`
- `reference_ausente`
- `reference_mayor_255`
- `currency_ausente`
- `currency_invalida`

Casos negativos NEQUI implementados:

- `amount_in_cents_ausente`
- `amount_in_cents_negativo`
- `amount_in_cents_mayor_maximo`
- `reference_ausente`
- `reference_mayor_255`
- `currency_ausente`
- `currency_invalida`
- `telefono_nequi_ausente`
- `telefono_nequi_invalido`

## Arquitectura

El proyecto aplica Screenplay Pattern y separa preparacion, ejecucion y validacion.

```text
Feature
  -> Steps
    -> Task
      -> Request
        -> Serenity Screenplay REST
    -> Question
      -> Validacion
```

Responsabilidades principales:

- `features`: describen escenarios en Gherkin.
- `steps`: conectan el lenguaje del negocio con tareas y preguntas.
- `tasks/services`: preparan el consumo del servicio.
- `interactions/services`: ejecutan requests genericos por metodo HTTP.
- `questions`: validan status, campos y body de respuesta.
- `models`: representan datos de request.
- `utils`: concentran configuracion comun, firma de integridad y especificacion REST.

## Estructura del proyecto

```text
.
├── pom.xml
├── README.md
├── AGENTS.md
├── .github
│   └── workflows
│       └── rest-automation.yml
└── src
    ├── main
    │   └── java/co/com/wompi/automation
    │       ├── constants/endpoints
    │       │   └── WompiEndpoints.java
    │       ├── interactions/services
    │       │   ├── delete/DeleteRequest.java
    │       │   ├── get/GetRequest.java
    │       │   ├── patch/PatchRequest.java
    │       │   ├── post/PostRequest.java
    │       │   └── put/PutRequest.java
    │       ├── models
    │       │   ├── RestRequest.java
    │       │   └── WompiTransactionData.java
    │       ├── questions
    │       │   ├── ResponseBody.java
    │       │   ├── ResponseErrorMessage.java
    │       │   ├── ResponseField.java
    │       │   └── ResponseStatusCode.java
    │       ├── tasks/services
    │       │   ├── CreateNequiTransaction.java
    │       │   ├── CreatePseTransaction.java
    │       │   ├── GetAcceptanceTokens.java
    │       │   ├── GetTransactionById.java
    │       │   └── GetPseFinancialInstitutions.java
    │       └── utils
    │           ├── EnvironmentConfig.java
    │           ├── IntegritySignatureGenerator.java
    │           └── RestSpecificationBuilder.java
    └── test
        ├── java/co/com/wompi/automation
        │   ├── runners/RestAutomationRunner.java
        │   └── steps
        │       ├── GeneralSteps.java
        │       └── WompiTransactionSteps.java
        └── resources
            ├── bodies/pse_transaction.json
            ├── data/stg/test-data.xlsx
            ├── features/wompi
            │   ├── create_nequi_transaction.feature
            │   ├── create_pse_transaction.feature
            │   ├── get_acceptance_tokens.feature
            │   └── get_pse_financial_institutions.feature
            ├── schemas/.gitkeep
            ├── serenity.conf
            └── logback-test.xml
```

## Configuracion de ambientes

El ambiente inicial es `stg` y se configura en:

```text
src/test/resources/serenity.conf
```

Propiedades principales:

- `wompi.base.url`
- `wompi.public.key`
- `wompi.private.key`
- `wompi.events.key`
- `wompi.integrity.key`

La URL base configurada para `stg` es:

```text
https://api-sandbox.co.uat.wompi.dev/v1
```

## Datos de prueba

El archivo de datos principal es:

```text
src/test/resources/data/stg/test-data.xlsx
```

Hojas actuales:

- `pse_transactions`: datos base para transacciones PSE.
- `pse_negative_cases`: matriz de casos negativos PSE, status esperado y mensaje esperado.

La referencia de transaccion se genera dinamicamente para evitar duplicados en UAT.

## Ejecucion local

Requisitos:

- Java 21
- Maven 3.9 o superior

Ejecutar todos los escenarios:

```bash
mvn clean verify -Denvironment=stg
```

Ejecutar toda la cobertura Wompi:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Wompi"
```

Ejecutar happy path:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Wompi and @HappyPath"
```

Ejecutar negativos:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@UnhappyPath"
```

Ejecutar solo PSE:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@PSE"
```

Ejecutar solo NEQUI:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@NEQUI"
```

Ejecutar creacion de transaccion:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Transactions and @Create"
```

## Tags disponibles

- `@Wompi`
- `@Transactions`
- `@Merchants`
- `@PSE`
- `@NEQUI`
- `@Create`
- `@HappyPath`
- `@UnhappyPath`
- `@Validation`
- `@AcceptanceTokens`
- `@FinancialInstitutions`
- `@Stg`

## Reportes

El reporte Serenity se genera automaticamente durante:

```bash
mvn clean verify -Denvironment=stg
```

Tambien puede agregarse manualmente:

```bash
mvn serenity:aggregate
```

Ubicacion del reporte:

```text
target/site/serenity/index.html
```

## GitHub Actions

El workflow se encuentra en:

```text
.github/workflows/rest-automation.yml
```

Disparadores:

- `workflow_dispatch`
- `push` a `master` o `main`
- `pull_request`

Parametros manuales:

- `environment`: ambiente de ejecucion. Valor por defecto: `stg`.
- `tags`: filtro Cucumber. Valor por defecto: `@Wompi and @HappyPath`.

El pipeline:

- Configura Java 21 con Temurin.
- Ejecuta `mvn clean verify`.
- Publica `target/site/serenity` como artefacto `serenity-report`.

## Convenciones de desarrollo

- Features en espanol con `#language: es`.
- Tags claros y minimos.
- Steps generales en `GeneralSteps`.
- Steps especificos con nombre corto terminado en `Steps`.
- Steps delgados, sin logica REST.
- Requests genericos por metodo HTTP.
- Requests ubicados en `interactions/services/<method>`.
- Tasks de consumo ubicadas en `tasks/services`.
- Endpoints centralizados en `WompiEndpoints`.
- Questions genericas reutilizables para status, campos y body.
- Firma de integridad centralizada en `IntegritySignatureGenerator`.
- Configuracion comun de REST centralizada en `RestSpecificationBuilder`.

## Reglas del patron Request

Cada Request debe:

- Recibir un `RestRequest`.
- Asegurar que el actor tenga `CallAnApi.at(request.getUrl())`.
- Ejecutar endpoints relativos desde `request.getEndpoint()`.
- Reutilizar `RestSpecificationBuilder`.
- No construir datos de prueba.
- No validar reglas de negocio.
- No conocer Excel.

## Prohibiciones

- No hardcodear URLs en steps, tasks o requests.
- No poner logica REST en Step Definitions.
- No crear un Request por endpoint si puede reutilizarse por metodo HTTP.
- No concatenar manualmente `baseUrl + endpoint` dentro de los Requests.
- No duplicar construccion de `RequestSpecification`.
- No usar sleeps.
- No mezclar preparacion de datos, ejecucion y validacion en una misma clase.
- No dejar valores sensibles en logs o reportes.

## Flujo para agregar nuevas peticiones

1. Crear o reutilizar endpoint en `WompiEndpoints`.
2. Crear o reutilizar modelo de datos si aplica.
3. Crear Task en `tasks/services`.
4. Reutilizar el Request generico del metodo HTTP.
5. Agregar steps delgados en una clase `*Steps`.
6. Crear feature en `src/test/resources/features/<service>`.
7. Reutilizar Questions genericas.
8. Ejecutar por tags y revisar Serenity Report.

## Validacion sugerida

Suite completa:

```bash
mvn clean verify -Denvironment=stg
```

Suite Wompi:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Wompi"
```

Negativos PSE:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@UnhappyPath"
```

Reporte:

```bash
mvn serenity:aggregate
```
