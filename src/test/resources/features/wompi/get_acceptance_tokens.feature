#language: es

@Wompi @Merchants @HappyPath @Stg
Característica: Consulta de tokens de aceptación Wompi

  @AcceptanceTokens
  Escenario: Consultar tokens de aceptación del comercio exitosamente
    Dado que Ana consulta los tokens de aceptación del comercio
    Entonces debería recibir el código de respuesta 200
    Y la respuesta debería contener el campo "data.presigned_acceptance.acceptance_token"
    Y la respuesta debería contener el campo "data.presigned_personal_data_auth.acceptance_token"
