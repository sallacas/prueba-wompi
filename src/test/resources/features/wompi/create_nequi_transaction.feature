#language: es

@Wompi @Transactions @NEQUI @Stg
Característica: Creación de transacciones NEQUI en Wompi

  @Create @HappyPath
  Escenario: Crear una transacción NEQUI exitosamente
    Dado que Ana prepara una transacción NEQUI válida
    Cuando consume el servicio de creación de transacción NEQUI
    Entonces debería recibir el código de respuesta 201
    Y el campo "data.payment_method_type" debería ser "NEQUI"
    Y el campo "data.status" debería ser "PENDING"

  @Create @UnhappyPath @Validation
  Esquema del escenario: Validar errores al crear una transacción NEQUI con datos inválidos
    Dado que Ana prepara una transacción NEQUI inválida con el caso "<caso>"
    Cuando consume el servicio de creación de transacción NEQUI
    Entonces debería recibir el código de respuesta <codigo>
    Y la respuesta debería contener el campo "<campo_error>"
    Y la respuesta debería contener el mensaje "<mensaje>"

    Ejemplos:
      | caso                         | codigo | campo_error    | mensaje                                   |
      | amount_in_cents_ausente      | 422    | error.messages | No está presente                          |
      | amount_in_cents_negativo     | 422    | error.messages | Debe ser mayor o igual a 0               |
      | amount_in_cents_mayor_maximo | 422    | error.messages | Debe ser menor o igual a 100000000000000 |
      | reference_ausente            | 422    | error.messages | No está presente                          |
      | reference_mayor_255          | 422    | error.messages | El tamaño no puede ser mayor que 255     |
      | currency_ausente             | 422    | error.messages | No está presente                          |
      | currency_invalida            | 422    | error.messages | Debe ser uno de estos: COP               |
      | telefono_nequi_ausente       | 422    | error.messages | No está presente                          |
      | telefono_nequi_invalido      | 422    | error.messages | El tamaño no puede ser menor que 10      |
