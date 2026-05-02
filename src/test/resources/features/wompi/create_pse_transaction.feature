#language: es

@Wompi @Transactions @PSE @Stg
Característica: Creación de transacciones PSE en Wompi

  @Create @HappyPath
  Escenario: Crear una transacción PSE exitosamente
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

  @Create @UnhappyPath @Validation
  Esquema del escenario: Validar errores al crear una transacción PSE con datos inválidos
    Dado que Ana prepara una transacción PSE inválida con el caso "<caso>"
    Cuando consume el servicio de creación de transacción PSE
    Entonces debería recibir el código de respuesta <codigo>
    Y la respuesta debería contener el campo "<campo_error>"
    Y la respuesta debería contener el mensaje "<mensaje>"

    Ejemplos:
      | caso                            | codigo | campo_error    | mensaje                                      |
      | amount_in_cents_ausente         | 422    | error.messages | No está presente                             |
      | amount_in_cents_negativo        | 422    | error.messages | Debe ser mayor o igual a 0                  |
      | amount_in_cents_mayor_maximo    | 422    | error.messages | Debe ser menor o igual a 100000000000000    |
      | reference_ausente               | 422    | error.messages | No está presente                             |
      | reference_mayor_255             | 422    | error.messages | El tamaño no puede ser mayor que 255        |
      | currency_ausente                | 422    | error.messages | No está presente                             |
      | currency_invalida               | 422    | error.messages | Debe ser uno de estos: COP                  |
