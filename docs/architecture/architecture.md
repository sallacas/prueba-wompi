# Arquitectura y flujos del framework REST

Este documento complementa el README con diagramas Mermaid para explicar como viaja un escenario desde Gherkin hasta Serenity Screenplay REST, usando como ejemplo el flujo PSE ya integrado.

## Flujo general del framework

```mermaid
flowchart TD
    A["Feature Gherkin<br/>src/test/resources/features"] --> B["Step Definition<br/>src/test/java/.../steps"]
    B --> C["Task de servicio<br/>src/main/java/.../tasks/services"]
    C --> D["RestRequest<br/>url, endpoint, headers, params, body"]
    D --> E["Request generico por metodo HTTP<br/>GetRequest, PostRequest, PutRequest, PatchRequest, DeleteRequest"]
    E --> F["CallAnApi.at(baseUrl)<br/>habilidad del actor"]
    E --> G["RestSpecificationBuilder<br/>headers, path params, query params, body, relaxedHTTPSValidation"]
    F --> H["Serenity Screenplay REST<br/>endpoint relativo"]
    G --> H
    H --> I["Response registrada por Serenity REST"]
    I --> J["Questions reutilizables<br/>ResponseStatusCode, ResponseField, ResponseBody"]
    J --> K["Validaciones del escenario"]
```

La idea central es mantener separadas las responsabilidades:

- El feature describe el comportamiento esperado.
- Los steps conectan lenguaje de negocio con Screenplay.
- Las Tasks preparan el consumo del servicio.
- Los Requests ejecutan HTTP de forma generica.
- Las Questions validan la respuesta.

## Ejemplo implementado: creacion PSE happy path

Feature usado como referencia:

```text
src/test/resources/features/wompi/create_pse_transaction.feature
```

Escenario:

```gherkin
Dado que Ana prepara una transacción PSE válida
Cuando consume el servicio de creación de transacción PSE
Entonces debería recibir el código de respuesta 201
Y el campo "data.payment_method_type" debería ser "PSE"
Y el campo "data.status" debería ser "PENDING"
Y guarda el id de la transacción creada
Cuando consulta la transacción PSE creada
Entonces debería recibir el código de respuesta 200
Y el campo "data.payment_method_type" debería ser "PSE"
Y el campo "data.status" debería ser "APPROVED"
```

```mermaid
sequenceDiagram
    autonumber
    participant Feature as create_pse_transaction.feature
    participant Steps as WompiTransactionSteps
    participant Tokens as GetAcceptanceTokens
    participant Data as PseTransactionData
    participant CreateTask as CreatePseTransaction
    participant PostReq as PostRequest
    participant Spec as RestSpecificationBuilder
    participant Wompi as Wompi API
    participant Questions as GeneralSteps y Questions
    participant GetTask as GetTransactionById
    participant GetReq as GetRequest

    Feature->>Steps: Dado que Ana prepara una transaccion PSE valida
    Steps->>Tokens: GetAcceptanceTokens.fromMerchant()
    Tokens->>GetReq: RestRequest con baseUrl, endpoint merchants y publicKey
    GetReq->>Spec: Aplica path params y HTTPS relajado
    GetReq->>Wompi: GET /merchants/{publicKey}
    Wompi-->>GetReq: Tokens de aceptacion
    GetReq-->>Steps: Response disponible en Serenity REST
    Steps->>Questions: Valida tokens no nulos
    Steps->>Data: validPseTransaction(acceptanceToken, personalDataToken)
    Data-->>Steps: Datos PSE con referencia dinamica y body firmable

    Feature->>Steps: Cuando consume el servicio de creacion de transaccion PSE
    Steps->>CreateTask: CreatePseTransaction.with(transactionData, omittedFields)
    CreateTask->>PostReq: RestRequest con baseUrl, endpoint transactions, headers y body
    PostReq->>Spec: Aplica headers, body y HTTPS relajado
    PostReq->>Wompi: POST /transactions
    Wompi-->>PostReq: 201 + data.id + estado PENDING
    PostReq-->>Questions: Response disponible
    Feature->>Questions: Entonces valida status 201, payment_method_type PSE y status PENDING
    Questions-->>Steps: Validaciones correctas

    Feature->>Steps: Y guarda el id de la transaccion creada
    Steps->>Questions: ResponseField.locatedBy("data.id")
    Questions-->>Steps: transactionId
    Steps->>Steps: actor.remember("createdTransactionId", transactionId)

    Feature->>Steps: Cuando consulta la transaccion PSE creada
    Steps->>GetTask: GetTransactionById.withId(transactionId)
    GetTask->>GetReq: RestRequest con baseUrl, endpoint transaction by id y path param
    GetReq->>Spec: Aplica headers, path params y HTTPS relajado
    GetReq->>Wompi: GET /transactions/{transactionId}
    Wompi-->>GetReq: 200 + estado final
    GetReq-->>Questions: Response disponible
    Feature->>Questions: Entonces valida status 200, payment_method_type PSE y status APPROVED
```

## Flujo negativo con Scenario Outline

El mismo feature contiene una matriz de casos negativos. Cada fila del `Examples` alimenta el step que prepara la transaccion invalida.

```mermaid
flowchart TD
    A["Examples del feature<br/>caso, codigo, campo_error, mensaje"] --> B["Step:<br/>prepara una transaccion PSE invalida con el caso"]
    B --> C["PseTransactionData.validPseTransaction(...)"]
    C --> D["PseTransactionData.withInvalidCase(caseId)"]
    B --> E["WompiTransactionData.omittedFieldsFor(caseId)"]
    D --> F["CreatePseTransaction.with(transactionData, omittedFields)"]
    E --> F
    F --> G["PostRequest"]
    G --> H["POST /transactions"]
    H --> I["Respuesta 422 esperada para datos invalidos"]
    I --> J["ResponseStatusCode.received()"]
    I --> K["ResponseField.locatedBy(campo_error)"]
    I --> L["ResponseBody.received() contiene mensaje"]
```

Ejemplos implementados:

- `amount_in_cents_ausente`
- `amount_in_cents_negativo`
- `amount_in_cents_mayor_maximo`
- `reference_ausente`
- `reference_mayor_255`
- `currency_ausente`
- `currency_invalida`

## Componentes clave

```mermaid
classDiagram
    class RestRequest {
        String url
        String endpoint
        Map headers
        Map pathParams
        Map queryParams
        Object body
    }

    class RestSpecificationBuilder {
        +from()
    }

    class GetRequest {
        +using()
        +performAs()
    }

    class PostRequest {
        +using()
        +performAs()
    }

    class CreatePseTransaction {
        +with()
        +performAs()
    }

    class ResponseField {
        +locatedBy()
    }

    class ResponseStatusCode {
        +received()
    }

    CreatePseTransaction --> RestRequest
    CreatePseTransaction --> PostRequest
    PostRequest --> RestSpecificationBuilder
    PostRequest --> RestRequest
    GetRequest --> RestSpecificationBuilder
    GetRequest --> RestRequest
```

## Lectura rapida del patron

Cuando se agrega un nuevo servicio, el camino recomendado es:

```mermaid
flowchart LR
    A["Nuevo escenario Gherkin"] --> B["Reutilizar o crear Step"]
    B --> C["Crear Task de servicio"]
    C --> D["Reutilizar RestRequest"]
    D --> E["Reutilizar Request HTTP generico"]
    E --> F["Reutilizar Questions"]
    F --> G["Ejecutar por tags y revisar Serenity Report"]
```
