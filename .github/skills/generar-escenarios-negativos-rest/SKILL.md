---
name: generar-escenarios-negativos-rest
description: "Generar escenarios negativos para servicios REST a partir de un body base, reglas de negocio o contrato esperado."
argument-hint: "Servicio, operación, método, body base, campos obligatorios, reglas, status codes y errores esperados"
---

# Skill: Generar escenarios negativos REST

## Cuándo usar

Usar este skill cuando el usuario solicite:

- Generar casos negativos para un servicio REST.
- Validar campos nulos, vacíos, inválidos o ausentes.
- Crear escenarios de error para un body base.
- Crear pruebas de contrato y validación funcional.
- Ampliar cobertura de una operación REST.

## Objetivo

Crear escenarios negativos mantenibles para una operación REST, usando:

- Feature en español.
- Tags mínimos.
- Scenario Outline cuando aplique.
- Datos desde Excel cuando aplique.
- Reutilización de steps, consume, requests y questions.
- Lógica de datos negativos encapsulada en models.

## Información necesaria

Identificar o preguntar:

1. Servicio.
2. Operación.
3. Método HTTP.
4. Endpoint.
5. Body base.
6. Campos obligatorios.
7. Campos opcionales.
8. Tipos de dato esperados.
9. Reglas de negocio.
10. Status codes esperados.
11. Mensajes de error esperados.
12. Si los datos negativos estarán en Excel o en Examples.

## Tipos de escenarios negativos

Generar según aplique:

### Campos obligatorios

- Campo nulo.
- Campo vacío.
- Campo ausente.
- Campo con espacios.
- Campo con longitud mínima inválida.
- Campo con longitud máxima excedida.

### Tipos de dato

- String enviado como número.
- Número enviado como string.
- Boolean inválido.
- Fecha con formato inválido.
- Objeto enviado como arreglo.
- Arreglo enviado como objeto.

### Reglas de negocio

- Llave inválida.
- Llave inexistente.
- Duplicados.
- Estado no permitido.
- Combinación inválida de campos.
- Moneda inválida.
- Tipo de documento inválido.
- Rol inválido.

### Request inválido

- Body vacío.
- JSON mal formado.
- Header obligatorio ausente.
- Header inválido.
- Path param ausente.
- Query param inválido.

## Plan obligatorio antes de modificar

Mostrar:

```md
## Plan de escenarios negativos

### Operación
<service>/<operation>

### Casos a crear
- Campo obligatorio nulo
- Campo obligatorio vacío
- Campo obligatorio ausente
- Formato inválido
- Llave inválida
- Body vacío

### Archivos a modificar
- Feature de la operación
- Model de datos de la operación
- Excel general de datos, si aplica
- Questions específicas, solo si son necesarias

### Reutilización
- GeneralSteps
- Consume existente
- Request existente
- Questions genéricas
- Model existente de la operación
```

## Ubicación

Los escenarios deben agregarse al feature de la operación:

```text
src/test/resources/features/<service>/<operation>.feature
```

Si no existe el feature, crearlo.

## Tags

Usar tags mínimos:

```gherkin
@Customers @Create @UnhappyPath @Stg
```

Si hay un tipo de error relevante:

```gherkin
@Customers @Create @UnhappyPath @Validation @Stg
```

No exceder tags innecesarios.

## Estilo recomendado con Scenario Outline

```gherkin
#language: es

@Customers @Create @UnhappyPath @Stg
Característica: Crear cliente

  Esquema del escenario: Validar errores al crear cliente con datos inválidos
    Dado que preparo la petición para crear un cliente con el caso "<caso>"
    Cuando consumo el servicio de creación de cliente
    Entonces debería recibir el código de respuesta <codigo>
    Y debería validar el mensaje de error "<mensaje>"

    Ejemplos:
      | caso                 | codigo | mensaje                    |
      | campo_nombre_nulo    | 400    | El nombre es obligatorio   |
      | campo_nombre_vacio   | 400    | El nombre es obligatorio   |
      | documento_invalido   | 400    | Documento inválido         |
```

## Manejo con Excel

Si se usa Excel, sugerir columnas mínimas:

```text
case_id
service
operation
method
scenario_type
expected_status
expected_error_message
request_body_reference
```

Inicialmente usar:

```text
src/test/resources/data/stg/test-data.xlsx
```

## Reglas de implementación

- No crear un step por cada caso negativo si se puede parametrizar.
- No poner lógica de casos negativos en steps.
- No usar builders de modelos dentro de steps para alterar datos por caso.
- Centralizar variantes negativas en el model de la operación, por ejemplo `withInvalidCase(caseId)`.
- Centralizar campos omitidos por caso en el model, por ejemplo `omittedFieldsFor(caseId)`.
- Centralizar construcción de body vacío, body parcial o body inválido en el model.
- No duplicar Consume.
- No duplicar Request.
- Usar Questions genéricas para status y mensajes.
- Crear Question específica solo cuando el mensaje o regla requiera lógica especial.
- Mantener los escenarios legibles.

## Implementación en Models

Al agregar escenarios negativos, revisar si existe un model de datos para la operación.

Si existe, extenderlo con:

- Método para construir el dato base válido.
- Método para aplicar el caso negativo por `caseId`.
- Método para resolver campos omitidos o body alterno por `caseId`.
- Método para construir el body final que usará el Consume.

Si no existe y la operación requiere body o datos de negocio, crearlo en:

```text
src/main/java/.../models
```

El step del Scenario Outline debe limitarse a recibir el `caseId`, pedir al model la variación correspondiente y ejecutar la Task.

## Validación sugerida

```bash
mvn clean verify -Denvironment=stg -Dcucumber.filter.tags="@UnhappyPath"
mvn serenity:aggregate
```

## Criterios de aceptación

Los escenarios negativos son correctos si:

- Cubren nulo, vacío, ausente e inválido cuando aplique.
- Validan status code.
- Validan mensaje o estructura de error.
- Reutilizan steps.
- Reutilizan Consume y Request existentes.
- Mantienen la lógica de casos negativos en models.
- No duplican lógica.
- Son mantenibles.
