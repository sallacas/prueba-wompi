# Prueba tecnica Wompi - Automatizacion REST

Proyecto base de automatizacion funcional para servicios REST de Wompi usando Java 21, Serenity BDD, Screenplay REST, Cucumber y Maven.

## Alcance

La prueba automatiza una integracion via API con Wompi para el metodo de pago PSE, excluyendo tarjeta de credito segun el reto tecnico.

Escenarios incluidos:

- Consulta de tokens de aceptacion del comercio.
- Consulta de instituciones financieras PSE.
- Creacion de una transaccion PSE.
- Validaciones negativas para creacion de transacciones PSE.

## Stack tecnico

- Java 21
- Maven
- Serenity BDD
- Serenity Screenplay REST
- Cucumber
- Lombok
- AssertJ
- Apache POI
- JSON Schema Validator
- Serenity Report

## Arquitectura

```text
Feature
  -> Step Definition
    -> Task
      -> Consume
        -> Request
          -> Serenity Screenplay REST
    -> Question
      -> Validacion
```

Los `Request` son genericos por metodo HTTP y reutilizan `RestSpecificationBuilder` para headers, path params, query params y body. Los `Task` preparan el consumo del servicio y las `Question` validan la respuesta.

## Estructura

```text
src
├── main/java/co/com/wompi/automation
│   ├── constants/endpoints
│   ├── interactions/services
│   ├── models
│   ├── questions
│   ├── tasks/services
│   └── utils
└── test
    ├── java/co/com/wompi/automation
    │   ├── runners
    │   └── steps
    └── resources
        ├── bodies
        ├── data/stg
        ├── features/wompi
        ├── schemas
        ├── serenity.conf
        └── logback-test.xml
```

## Ambiente

El ambiente inicial es `stg` y queda configurado en `src/test/resources/serenity.conf`.

URL base:

```text
https://api-sandbox.co.uat.wompi.dev/v1
```

## Ejecucion

Ejecutar todos los escenarios:

```bash
mvn clean verify -Denvironment=stg
```

Ejecutar por tags:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Wompi and @HappyPath"
```

Ejecutar solo PSE:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@PSE"
```

Ejecutar escenarios negativos:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@UnhappyPath"
```

Generar reporte Serenity:

```bash
mvn serenity:aggregate
```

El reporte queda en:

```text
target/site/serenity/index.html
```

## Convenciones aplicadas

- Features en espanol con `#language: es`.
- Tags claros por dominio, operacion y camino de prueba.
- Steps delgados, sin logica REST.
- Endpoints centralizados en enums.
- Requests genericos por metodo HTTP.
- `CallAnApi.at(request.getUrl())` antes de ejecutar cada request.
- Endpoints relativos desde `request.getEndpoint()`.
- Firma de integridad SHA-256 generada en utilidad dedicada.

## Datos de prueba

El archivo inicial queda en:

```text
src/test/resources/data/stg/test-data.xlsx
```

La referencia de transaccion se genera dinamicamente para evitar duplicados.

La hoja `pse_negative_cases` documenta la matriz negativa de PSE:

- `amount_in_cents_ausente`
- `amount_in_cents_negativo`
- `amount_in_cents_mayor_maximo`
- `reference_ausente`
- `reference_mayor_255`
- `currency_ausente`
- `currency_invalida`

## Validacion sugerida

```bash
mvn clean verify -Denvironment=stg
mvn serenity:aggregate
```

Por tags:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Wompi and @HappyPath"
```

Negativos:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@UnhappyPath"
```
