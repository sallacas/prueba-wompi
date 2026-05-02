#language: es

@Wompi @PSE @HappyPath @Stg
Característica: Consulta de instituciones financieras PSE

  @FinancialInstitutions
  Escenario: Consultar instituciones financieras disponibles para PSE
    Dado que Ana consulta los tokens de aceptación del comercio
    Cuando consulta las instituciones financieras de PSE
    Entonces debería recibir el código de respuesta 200
    Y la respuesta debería contener el campo "data[0].financial_institution_code"
