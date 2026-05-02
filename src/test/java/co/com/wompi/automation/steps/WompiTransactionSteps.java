package co.com.wompi.automation.steps;

import co.com.wompi.automation.models.WompiTransactionData;
import co.com.wompi.automation.questions.ResponseField;
import co.com.wompi.automation.tasks.services.CreatePseTransaction;
import co.com.wompi.automation.tasks.services.GetAcceptanceTokens;
import co.com.wompi.automation.tasks.services.GetPseFinancialInstitutions;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import java.time.Instant;
import net.serenitybdd.screenplay.actors.OnStage;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.notNullValue;

public class WompiTransactionSteps {

    private WompiTransactionData transactionData;

    @Dado("que {word} consulta los tokens de aceptación del comercio")
    public void actorGetsAcceptanceTokens(String actorName) {
        OnStage.theActorCalled(actorName).attemptsTo(GetAcceptanceTokens.fromMerchant());
    }

    @Cuando("consulta las instituciones financieras de PSE")
    public void getPseFinancialInstitutions() {
        OnStage.theActorInTheSpotlight().attemptsTo(GetPseFinancialInstitutions.availableInWompi());
    }

    @Dado("que {word} prepara una transacción PSE válida")
    public void actorPreparesAValidPseTransaction(String actorName) {
        OnStage.theActorCalled(actorName).attemptsTo(GetAcceptanceTokens.fromMerchant());
        OnStage.theActorInTheSpotlight().should(
            seeThat(ResponseField.locatedBy("data.presigned_acceptance.acceptance_token"), notNullValue()),
            seeThat(ResponseField.locatedBy("data.presigned_personal_data_auth.acceptance_token"), notNullValue())
        );

        String acceptanceToken = ResponseField.<String>locatedBy("data.presigned_acceptance.acceptance_token")
            .answeredBy(OnStage.theActorInTheSpotlight());
        String personalDataToken = ResponseField.<String>locatedBy("data.presigned_personal_data_auth.acceptance_token")
            .answeredBy(OnStage.theActorInTheSpotlight());
        String reference = "WOMPI-PSE-" + Instant.now().toEpochMilli();

        transactionData = WompiTransactionData.builder()
            .reference(reference)
            .amountInCents(150000)
            .currency("COP")
            .customerEmail("qa.wompi@example.com")
            .phoneNumber("3107654321")
            .userType(0)
            .userLegalIdType("CC")
            .userLegalId("1099888777")
            .financialInstitutionCode("1")
            .paymentDescription("Pago prueba Wompi PSE")
            .redirectUrl("https://comercio.example.com/resumen")
            .acceptanceToken(acceptanceToken)
            .acceptPersonalAuth(personalDataToken)
            .build();
    }

    @Cuando("consume el servicio de creación de transacción PSE")
    public void createPseTransaction() {
        OnStage.theActorInTheSpotlight().attemptsTo(CreatePseTransaction.with(transactionData));
    }
}
