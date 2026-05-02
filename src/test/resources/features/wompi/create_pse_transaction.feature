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

  @Create @UnhappyPath @Validation
  Esquema del escenario: Validar errores al crear una transacción PSE con datos inválidos
    Dado que Ana prepara una transacción PSE inválida con el caso "<caso>"
    Cuando consume el servicio de creación de transacción PSE
    Entonces debería recibir el código de respuesta <codigo>
    Y la respuesta debería contener el campo "<campo_error>"

    Ejemplos:
      | caso                             | codigo | campo_error     |
      | monto_cero                       | 422    | error.messages  |
      | moneda_invalida                  | 422    | error.messages  |
      | firma_invalida                   | 422    | error.messages  |
      | token_aceptacion_ausente         | 422    | error.messages  |
      | documento_invalido               | 422    | error.messages  |
      | body_vacio                       | 422    | error.messages  |
