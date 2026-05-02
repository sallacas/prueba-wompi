#language: es

@Wompi @Transactions @PSE @HappyPath @Stg
Característica: Creación de transacciones PSE en Wompi

  @Create
  Escenario: Crear una transacción PSE exitosamente
    Dado que Ana prepara una transacción PSE válida
    Cuando consume el servicio de creación de transacción PSE
    Entonces debería recibir el código de respuesta 201
    Y el campo "data.payment_method_type" debería ser "PSE"
    Y el campo "data.status" debería ser "PENDING"
