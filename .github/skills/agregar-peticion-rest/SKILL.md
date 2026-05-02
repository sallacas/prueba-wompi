---
name: agregar-peticion-rest
description: "Agregar una nueva petición REST a un proyecto Serenity Screenplay REST existente, reutilizando steps, requests, questions y estructura estándar."
argument-hint: "Servicio, operación, método HTTP, endpoint, headers, params, body, validaciones esperadas"
---

# Skill: Agregar petición REST

## Cuándo usar

Usar este skill cuando el usuario solicite:

- Agregar un nuevo endpoint REST.
- Automatizar una nueva petición.
- Crear pruebas para GET, POST, PUT, PATCH o DELETE.
- Añadir escenarios positivos y negativos para un servicio existente.
- Crear feature, steps, consume, request, models y questions para una operación.

## Objetivo

Agregar una nueva petición REST respetando el estándar:

```text
Feature
  -> Steps
    -> Task
      -> Consume
        -> Request
    -> Questions
```

## Información necesaria

Antes de implementar, identificar o preguntar:

1. Nombre del servicio. Ejemplo: `customers`.
2. Nombre de la operación. Ejemplo: `create_customer`.
3. Método HTTP: GET, POST, PUT, PATCH o DELETE.
4. Endpoint. Ejemplo: `/customers/{key}`.
5. Ambiente objetivo. Por defecto: `stg`.
6. Path params.
7. Query params.
8. Headers.
9. Body request.
10. Response esperado.
11. Status code esperado.
12. Campos obligatorios a validar.
13. Mensajes de error a validar.
14. Fuente de datos en Excel.
15. Tags requeridos.

## Plan obligatorio antes de modificar

Antes de crear o modificar archivos, mostrar:

```md
## Plan para agregar petición REST

### Servicio
<service>

### Operación
<operation>

### Método
<HTTP method>

### Archivos a crear
- src/test/resources/features/<service>/<operation>.feature
- src/main/java/.../models/<Operation>Data.java, si la operación requiere datos de negocio o body
- src/main/java/.../tasks/services/Consume<Operation>.java
- src/main/java/.../interactions/services/<type>/<Method>Request.java, si no existe
- src/main/java/.../constants/endpoints/<Service>Endpoints.java, si no existe
- src/test/java/.../steps/<Service>Steps.java, si aplica

### Archivos a reutilizar
- GeneralSteps.java
- RestRequest.java
- Models existentes del servicio, si aplican
- Questions genéricas
- Requests existentes por método, si existen

### Archivos a modificar
- Enum de endpoints del servicio
- Excel de datos general, si aplica
- README, si aplica

### Supuestos
- Se reutilizarán steps existentes cuando sea posible.
- Se reutilizarán Questions genéricas cuando sea posible.
- La lógica de datos, bodies y casos negativos quedará en models.
- Se usará ambiente stg si no se indica otro.
```

## Reglas de reutilización

Antes de crear una clase nueva, revisar si ya existe:

- Request genérico para el método HTTP.
- Question genérica para status code.
- Question genérica para campos del response.
- GeneralSteps reutilizable.
- Enum de endpoints del servicio.
- Modelo de request o response.
- Modelo de datos de negocio para la operación.
- Utilidad para Excel.
- Utilidad para environment config.

No duplicar clases si ya existe una equivalente.

## Ubicación de archivos

### Feature

```text
src/test/resources/features/<service>/<operation>.feature
```

Ejemplo:

```text
src/test/resources/features/customers/create_customer.feature
```

### Consume

```text
src/main/java/.../tasks/services/Consume<Operation>.java
```

Ejemplo:

```text
src/main/java/.../tasks/services/ConsumeCreateCustomer.java
```

### Request

```text
src/main/java/.../interactions/services/<type>/<Method>Request.java
```

Ejemplo:

```text
src/main/java/.../interactions/services/post/PostRequest.java
```

`<type>` debe ser el método HTTP en minúscula: `get`, `post`, `put`, `patch` o `delete`.

### Endpoints

```text
src/main/java/.../constants/endpoints/<Service>Endpoints.java
```

Ejemplo:

```text
src/main/java/.../constants/endpoints/CustomerEndpoints.java
```

### Steps generales

```text
src/test/java/.../steps/GeneralSteps.java
```

### Steps específicos

```text
src/test/java/.../steps/<ShortName>Steps.java
```

Ejemplos:

```text
CustomerSteps.java
AccountSteps.java
MerchantSteps.java
```

### Models de operación

```text
src/main/java/.../models/<Operation>Data.java
```

Ejemplos:

```text
CustomerCreationData.java
PaymentTransactionData.java
MerchantQueryData.java
```

## Convención de tags

Usar tags claros y mínimos:

```gherkin
@Customers @Create @HappyPath @Stg
```

Para negativos:

```gherkin
@Customers @Create @UnhappyPath @Stg
```

No usar `@Rest` por defecto.

## Convención Gherkin

Todo feature debe iniciar con:

```gherkin
#language: es
```

Ejemplo:

```gherkin
#language: es

@Customers @Create @HappyPath @Stg
Característica: Crear cliente

  Escenario: Crear cliente natural originador exitosamente
    Dado que preparo la petición para crear un cliente
    Cuando consumo el servicio de creación de cliente
    Entonces debería recibir el código de respuesta 201
    Y debería validar los campos esperados de la respuesta
```

## Manejo de datos

Inicialmente usar:

```text
src/test/resources/data/stg/test-data.xlsx
```

Si la operación requiere varias combinaciones, usar `Scenario Outline` con ejemplos o leer filas desde Excel según el estándar del proyecto.

## Implementación de Consume

El Consume debe:

- Recibir los datos necesarios.
- Construir `RestRequest`.
- Usar URL desde serenity.conf.
- Usar endpoint desde enum.
- Agregar headers si aplican.
- Agregar path params si aplican.
- Agregar query params si aplican.
- Agregar body si aplica, delegando su construcción al modelo de operación.
- Llamar al Request correspondiente.

No debe validar response.
No debe contener reglas de creación de datos válidos o inválidos si existe un modelo que pueda encapsularlas.

## Implementación de Models

Cuando la operación requiera datos de negocio, body request o variaciones de prueba, crear o reutilizar un modelo en `models`.

El modelo debe:

- Exponer fábricas para datos válidos, por ejemplo `validCreateCustomer(...)`.
- Exponer transformaciones para casos negativos, por ejemplo `withInvalidCase(caseId)`.
- Exponer campos omitidos por caso, por ejemplo `omittedFieldsFor(caseId)`.
- Construir el body request, por ejemplo `toCreateCustomerBody(...)`.
- Encapsular valores derivados del objeto, como referencias únicas, firmas, objetos anidados o valores por defecto.

El modelo no debe:

- Ejecutar Requests.
- Usar `OnStage`.
- Validar responses.
- Leer Excel directamente.
- Conocer clases de steps.

## Implementación de Steps

Los steps específicos deben contener únicamente los steps:

- Definiciones `@Dado`, `@Cuando`, `@Entonces` o equivalentes.
- Llamadas a Tasks con `OnStage`.
- Validaciones delegadas a Questions.
- Estado mínimo necesario entre steps, por ejemplo una instancia del modelo ya preparada.

Los steps no deben:

- Construir bodies.
- Usar builders para armar objetos de negocio.
- Tener `switch` o `if` con la lógica de casos positivos/negativos.
- Resolver firmas, referencias, campos omitidos ni estructuras anidadas.
- Leer datos desde Excel si existe una utilidad o modelo que lo haga.

## Implementación de Request

El Request debe:

- Recibir `RestRequest`.
- Asegurar `CallAnApi.at(request.getUrl())` en el actor si aún no tiene esa habilidad.
- Ejecutar el endpoint relativo desde `request.getEndpoint()`.
- Usar `RestSpecificationBuilder.from(specification, request)` para headers, params, body y `relaxedHTTPSValidation()`.
- Ejecutar el método HTTP correspondiente.
- Usar Serenity Screenplay REST.
- Ser reutilizable para el servicio y método.

No debe construir body ni leer Excel.

Ejemplo base:

```java
if (CallAnApi.as(actor) == null) {
    actor.can(CallAnApi.at(request.getUrl()));
}

actor.attemptsTo(
    Post.to(request.getEndpoint())
        .with(specification -> RestSpecificationBuilder.from(specification, request))
);
```

No usar:

```java
Post.to(request.getUrl() + request.getEndpoint())
```

No duplicar dentro de cada Request bloques como:

```java
if (request.getHeaders() != null) {
    specification.headers(request.getHeaders());
}
```

Si el proyecto no tiene `RestSpecificationBuilder`, crearlo en `utils` antes de agregar el nuevo Request.

## Validaciones

Usar Questions genéricas inicialmente:

- `ResponseStatusCode`
- `ResponseField`
- `ResponseBody`
- `ResponseErrorMessage`

Crear Question específica solo si la validación tiene regla propia del servicio.

## Actualización de endpoint enum

Agregar el endpoint al enum del servicio.

Ejemplo:

```java
CREATE_CUSTOMER("/customers/{key}");
```

El enum debe exponer el valor del endpoint con un método claro, por ejemplo:

```java
public String getPath() {
    return path;
}
```

## Validación sugerida

Al finalizar, indicar:

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@Customers and @Create"
mvn serenity:aggregate
```

## Criterios de aceptación

La petición agregada es correcta si:

- Tiene feature por operación.
- Usa tags mínimos y claros.
- Reutiliza steps si aplica.
- Tiene Consume en la ruta estándar.
- Tiene lógica de datos y body request encapsulada en models cuando aplica.
- Tiene Request en la ruta estándar.
- Usa `RestRequest`.
- Reutiliza `RestSpecificationBuilder` si construye especificaciones REST.
- Usa endpoint desde enum.
- No hardcodea URL.
- No duplica Requests existentes.
- Valida status code y campos mínimos.
- Compila y ejecuta con Maven.
