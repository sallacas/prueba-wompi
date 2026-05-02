# Prueba tecnica Wompi - Automatizacion REST

Proyecto de automatizacion funcional para servicios REST de Wompi usando Java 21, Maven, Serenity BDD, Screenplay REST y Cucumber.

El alcance principal es validar la integracion via API para metodos de pago PSE y NEQUI, excluyendo tarjeta de credito segun el reto tecnico. La suite documenta y automatiza consultas de configuracion del comercio, consulta de instituciones financieras PSE y creacion de transacciones Wompi con escenarios positivos y negativos.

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

## Documentacion adicional

- [Arquitectura y flujos del framework REST](docs/architecture/architecture.md)
- [Uso de agentes y skills](docs/ai/ai-usage.md)
- [Prompts sugeridos y usados](docs/ai/prompts-used.md)

## Como funciona el framework

El framework usa Screenplay Pattern para separar el lenguaje del negocio, la preparacion del request, la ejecucion HTTP y las validaciones.

```text
Feature
  -> Step Definition
    -> Task de servicio
      -> RestRequest
        -> Request generico por metodo HTTP
          -> Serenity Screenplay REST
    -> Question reutilizable
      -> Validacion de respuesta
```

El flujo tecnico es:

1. El feature describe el escenario en Gherkin y en espanol.
2. El step traduce la frase del escenario a acciones Screenplay.
3. La Task prepara el consumo del servicio: URL base, endpoint, headers, path params, query params y body.
4. La Task construye un `RestRequest`.
5. El Request generico (`GetRequest`, `PostRequest`, etc.) asigna `CallAnApi.at(request.getUrl())` al actor si aun no lo tiene.
6. El Request ejecuta el endpoint relativo con Serenity Screenplay REST.
7. `RestSpecificationBuilder` aplica headers, path params, query params, body y `relaxedHTTPSValidation()`.
8. Las Questions leen la ultima respuesta registrada por Serenity REST y validan status, campos, body o mensajes.

## Arquitectura del proyecto

Responsabilidades principales:

- `features`: escenarios de negocio en Gherkin.
- `steps`: puente entre Gherkin y Screenplay; deben mantenerse delgados.
- `tasks/services`: preparan los consumos REST especificos del dominio Wompi.
- `interactions/services`: ejecutan requests genericos por metodo HTTP.
- `models`: representan datos de transacciones y el modelo comun `RestRequest`.
- `questions`: validaciones reutilizables sobre la respuesta.
- `constants/endpoints`: endpoints centralizados.
- `utils`: configuracion de ambientes, firma de integridad y construccion de especificaciones REST.

```text
src/main/java/co/com/wompi/automation
├── constants/endpoints
│   └── WompiEndpoints.java
├── interactions/services
│   ├── delete/DeleteRequest.java
│   ├── get/GetRequest.java
│   ├── patch/PatchRequest.java
│   ├── post/PostRequest.java
│   └── put/PutRequest.java
├── models
│   ├── NequiTransactionData.java
│   ├── PseTransactionData.java
│   ├── RestRequest.java
│   └── WompiTransactionData.java
├── questions
│   ├── ResponseBody.java
│   ├── ResponseErrorMessage.java
│   ├── ResponseField.java
│   └── ResponseStatusCode.java
├── tasks/services
│   ├── CreateNequiTransaction.java
│   ├── CreatePseTransaction.java
│   ├── GetAcceptanceTokens.java
│   ├── GetPseFinancialInstitutions.java
│   └── GetTransactionById.java
└── utils
    ├── EnvironmentConfig.java
    ├── IntegritySignatureGenerator.java
    └── RestSpecificationBuilder.java
```

## Estructura de pruebas

```text
src/test
├── java/co/com/wompi/automation
│   ├── runners/RestAutomationRunner.java
│   └── steps
│       ├── GeneralSteps.java
│       └── WompiTransactionSteps.java
└── resources
    ├── bodies
    │   └── pse_transaction.json
    ├── data/stg
    │   └── test-data.xlsx
    ├── features/wompi
    │   ├── create_nequi_transaction.feature
    │   ├── create_pse_transaction.feature
    │   ├── get_acceptance_tokens.feature
    │   └── get_pse_financial_institutions.feature
    ├── schemas
    │   └── .gitkeep
    ├── serenity.conf
    └── logback-test.xml
```

## Flujos integrados

### Consulta de tokens de aceptacion

Feature:

```text
src/test/resources/features/wompi/get_acceptance_tokens.feature
```

Objetivo: consultar los tokens de aceptacion requeridos por Wompi para crear transacciones.

Flujo:

```text
Dado que Ana consulta los tokens de aceptacion del comercio
  -> WompiTransactionSteps.actorGetsAcceptanceTokens
    -> GetAcceptanceTokens.fromMerchant()
      -> RestRequest
        url: wompi.base.url
        endpoint: WompiEndpoints.MERCHANTS
        path param: publicKey
      -> GetRequest
        -> GET /merchants/{publicKey}
  -> GeneralSteps valida status 200
  -> ResponseField valida:
     data.presigned_acceptance.acceptance_token
     data.presigned_personal_data_auth.acceptance_token
```

Este flujo tambien se reutiliza internamente antes de crear transacciones PSE y NEQUI, porque ambos metodos necesitan `acceptance_token` y `accept_personal_auth`.

### Consulta de instituciones financieras PSE

Feature:

```text
src/test/resources/features/wompi/get_pse_financial_institutions.feature
```

Objetivo: consultar bancos o instituciones disponibles para pagar por PSE.

Flujo:

```text
Dado que Ana consulta los tokens de aceptacion del comercio
Cuando consulta las instituciones financieras de PSE
  -> WompiTransactionSteps.getPseFinancialInstitutions
    -> GetPseFinancialInstitutions.availableInWompi()
      -> RestRequest
        url: wompi.base.url
        endpoint: WompiEndpoints.PSE_FINANCIAL_INSTITUTIONS
        headers:
          Authorization: Bearer wompi.public.key
          Accept: application/json
      -> GetRequest
        -> GET endpoint relativo de instituciones PSE
  -> GeneralSteps valida status 200
  -> ResponseField valida data[0].financial_institution_code
```

### Creacion de transaccion PSE

Feature:

```text
src/test/resources/features/wompi/create_pse_transaction.feature
```

Objetivo: crear una transaccion PSE y consultar su estado final por id.

Flujo happy path:

```text
Dado que Ana prepara una transaccion PSE valida
  -> WompiTransactionSteps.actorPreparesAValidPseTransaction
    -> GetAcceptanceTokens.fromMerchant()
    -> PseTransactionData.validPseTransaction(...)
      datos base:
        amount_in_cents: 150000
        currency: COP
        payment_method_type: PSE
        financial_institution_code: 1
        reference: WOMPI-PSE-{timestamp}

Cuando consume el servicio de creacion de transaccion PSE
  -> CreatePseTransaction.with(transactionData, omittedFields)
    -> RestRequest
      url: wompi.base.url
      endpoint: WompiEndpoints.TRANSACTIONS
      headers:
        Authorization: Bearer wompi.private.key
        Content-Type: application/json
        Accept: application/json
      body: transactionData.toBody(...)
    -> PostRequest
      -> POST endpoint relativo de transacciones

Entonces valida:
  -> status 201
  -> data.payment_method_type = PSE
  -> data.status = PENDING

Y guarda el id de la transaccion creada
  -> ResponseField.locatedBy("data.id")
  -> actor.remember("createdTransactionId", transactionId)

Cuando consulta la transaccion PSE creada
  -> GetTransactionById.withId(transactionId)
    -> RestRequest
      url: wompi.base.url
      endpoint: WompiEndpoints.TRANSACTION_BY_ID
      path param: transactionId
      Authorization: Bearer wompi.public.key
    -> GetRequest

Entonces valida:
  -> status 200
  -> data.payment_method_type = PSE
  -> data.status = APPROVED
```

Flujo negativo PSE:

```text
Dado que Ana prepara una transaccion PSE invalida con el caso "<caso>"
  -> parte de PseTransactionData.validPseTransaction(...)
  -> aplica PseTransactionData.withInvalidCase(caseId)
  -> calcula omittedFields con WompiTransactionData.omittedFieldsFor(caseId)
Cuando consume el servicio de creacion de transaccion PSE
Entonces valida:
  -> status esperado del ejemplo
  -> campo de error esperado
  -> mensaje esperado en el body
```

Casos negativos PSE integrados:

- `amount_in_cents_ausente`
- `amount_in_cents_negativo`
- `amount_in_cents_mayor_maximo`
- `reference_ausente`
- `reference_mayor_255`
- `currency_ausente`
- `currency_invalida`

### Creacion de transaccion NEQUI

Feature:

```text
src/test/resources/features/wompi/create_nequi_transaction.feature
```

Objetivo: crear una transaccion NEQUI y validar la respuesta inicial de Wompi.

Flujo happy path:

```text
Dado que Ana prepara una transaccion NEQUI valida
  -> WompiTransactionSteps.actorPreparesAValidNequiTransaction
    -> GetAcceptanceTokens.fromMerchant()
    -> NequiTransactionData.validNequiTransaction(...)
      datos base:
        amount_in_cents: 150000
        currency: COP
        payment_method_type: NEQUI
        phone_number: 3107654321
        reference: WOMPI-NEQUI-{timestamp}

Cuando consume el servicio de creacion de transaccion NEQUI
  -> CreateNequiTransaction.with(transactionData, omittedFields)
    -> RestRequest
      url: wompi.base.url
      endpoint: WompiEndpoints.TRANSACTIONS
      headers:
        Authorization: Bearer wompi.private.key
        Content-Type: application/json
        Accept: application/json
      body: transactionData.toBody(...)
    -> PostRequest

Entonces valida:
  -> status 201
  -> data.payment_method_type = NEQUI
  -> data.status = PENDING
```

Flujo negativo NEQUI:

```text
Dado que Ana prepara una transaccion NEQUI invalida con el caso "<caso>"
  -> parte de NequiTransactionData.validNequiTransaction(...)
  -> aplica NequiTransactionData.withInvalidCase(caseId)
  -> calcula omittedFields con WompiTransactionData.omittedFieldsFor(caseId)
Cuando consume el servicio de creacion de transaccion NEQUI
Entonces valida:
  -> status esperado del ejemplo
  -> campo de error esperado
  -> mensaje esperado en el body
```

Casos negativos NEQUI integrados:

- `amount_in_cents_ausente`
- `amount_in_cents_negativo`
- `amount_in_cents_mayor_maximo`
- `reference_ausente`
- `reference_mayor_255`
- `currency_ausente`
- `currency_invalida`
- `telefono_nequi_ausente`
- `telefono_nequi_invalido`

## Modelo RestRequest

`RestRequest` es el contrato comun entre las Tasks y los Requests genericos.

Campos principales:

- `url`: URL base del ambiente.
- `endpoint`: endpoint relativo.
- `headers`: headers HTTP.
- `pathParams`: parametros de ruta.
- `queryParams`: parametros query.
- `body`: payload enviado al servicio.

Este modelo permite que las Tasks se enfoquen en preparar el consumo y que los Requests genericos se enfoquen solo en ejecutar el metodo HTTP.

## Firma de integridad

Las transacciones Wompi requieren firma de integridad. El framework la centraliza en:

```text
src/main/java/co/com/wompi/automation/utils/IntegritySignatureGenerator.java
```

La firma se genera con SHA-256 a partir de:

```text
reference + amountInCents + currency + integritySecret
```

Los modelos `PseTransactionData` y `NequiTransactionData` llaman esta utilidad al construir el body, salvo cuando un caso negativo define una firma invalida.

## Validaciones reutilizables

Los steps generales viven en:

```text
src/test/java/co/com/wompi/automation/steps/GeneralSteps.java
```

Validaciones disponibles:

- Codigo de respuesta: `ResponseStatusCode.received()`.
- Campo presente por JSONPath: `ResponseField.locatedBy(jsonPath)`.
- Valor esperado por JSONPath: `ResponseField.locatedBy(jsonPath)`.
- Mensaje contenido en el body: `ResponseBody.received()`.

Esto evita duplicar validaciones por servicio y permite que nuevos features reutilicen frases Gherkin ya existentes.

## Configuracion de ambientes

El ambiente inicial es `stg` y se configura en:

```text
src/test/resources/serenity.conf
```

Propiedades usadas por las Tasks:

- `wompi.base.url`
- `wompi.public.key`
- `wompi.private.key`
- `wompi.events.key`
- `wompi.integrity.key`

La ejecucion selecciona ambiente con:

```bash
mvn clean verify -Denvironment=stg
```

## Datos de prueba

El archivo de datos principal del proyecto es:

```text
src/test/resources/data/stg/test-data.xlsx
```

Adicionalmente, los modelos actuales construyen datos base para PSE y NEQUI desde codigo, incluyendo referencias dinamicas con timestamp para evitar duplicados:

```text
WOMPI-PSE-{timestamp}
WOMPI-NEQUI-{timestamp}
```

Cuando el proyecto crezca, los datos variables pueden moverse al Excel manteniendo los modelos como traductores hacia el body esperado por Wompi.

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

El reporte Serenity se genera durante:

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
- Tags claros, necesarios y no excesivos.
- Steps generales en `GeneralSteps`.
- Steps especificos con nombre corto terminado en `Steps`.
- Steps delgados, sin logica REST ni construccion compleja de payloads.
- Tasks de consumo ubicadas en `tasks/services`.
- Requests genericos por metodo HTTP en `interactions/services/<method>`.
- Endpoints centralizados en `WompiEndpoints`.
- Questions genericas reutilizables para status, campos, body y mensajes.
- Configuracion REST comun centralizada en `RestSpecificationBuilder`.
- Firma de integridad centralizada en `IntegritySignatureGenerator`.

## Reglas del patron Request

Cada Request debe:

- Recibir un `RestRequest`.
- Asegurar que el actor tenga `CallAnApi.at(request.getUrl())`.
- Ejecutar endpoints relativos desde `request.getEndpoint()`.
- Reutilizar `RestSpecificationBuilder`.
- No construir datos de prueba.
- No validar reglas de negocio.
- No conocer Excel.
- No concatenar manualmente `baseUrl + endpoint`.

## Flujo para agregar nuevas peticiones

1. Crear o reutilizar endpoint en `WompiEndpoints`.
2. Crear o reutilizar modelo de datos si aplica.
3. Crear una Task en `tasks/services`.
4. Construir un `RestRequest` con URL, endpoint, headers, params y body.
5. Reutilizar el Request generico del metodo HTTP.
6. Agregar steps delgados en una clase `*Steps`.
7. Crear feature en `src/test/resources/features/<service>`.
8. Reutilizar Questions genericas.
9. Ejecutar por tags y revisar Serenity Report.

## Prohibiciones

- No hardcodear URLs en steps, tasks o requests.
- No poner logica REST en Step Definitions.
- No crear un Request por endpoint si puede reutilizarse por metodo HTTP.
- No concatenar manualmente `baseUrl + endpoint` dentro de los Requests.
- No duplicar construccion de `RequestSpecification`.
- No usar sleeps.
- No mezclar preparacion de datos, ejecucion y validacion en una misma clase.
- No dejar valores sensibles en logs o reportes.

## Validacion sugerida

Suite completa:

```bash
mvn clean verify -Denvironment=stg
```

Suite Wompi:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Wompi"
```

Negativos:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@UnhappyPath"
```

Reporte:

```bash
mvn serenity:aggregate
```
