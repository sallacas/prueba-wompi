package co.com.wompi.automation.steps;

import co.com.wompi.automation.models.NequiTransactionData;
import co.com.wompi.automation.models.PseTransactionData;
import co.com.wompi.automation.models.WompiTransactionData;
import co.com.wompi.automation.questions.ResponseField;
import co.com.wompi.automation.tasks.services.CreateNequiTransaction;
import co.com.wompi.automation.tasks.services.CreatePseTransaction;
import co.com.wompi.automation.tasks.services.GetAcceptanceTokens;
import co.com.wompi.automation.tasks.services.GetPseFinancialInstitutions;
import co.com.wompi.automation.tasks.services.GetTransactionById;
import co.com.wompi.automation.interactions.Wait;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import java.util.Set;
import net.serenitybdd.screenplay.actors.OnStage;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.notNullValue;

public class WompiTransactionSteps {

    private static final String CREATED_TRANSACTION_ID = "createdTransactionId";

    private WompiTransactionData transactionData;
    private Set<String> omittedFields = Set.of();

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
        AcceptanceTokens tokens = acceptanceTokensFor(actorName);
        transactionData = PseTransactionData.validPseTransaction(tokens.acceptanceToken(), tokens.personalDataToken());
        omittedFields = Set.of();
    }

    @Dado("que {word} prepara una transacción PSE inválida con el caso {string}")
    public void actorPreparesAnInvalidPseTransaction(String actorName, String caseId) {
        actorPreparesAValidPseTransaction(actorName);
        transactionData = transactionData.withInvalidCase(caseId);
        omittedFields = WompiTransactionData.omittedFieldsFor(caseId);
    }

    @Cuando("consume el servicio de creación de transacción PSE")
    public void createPseTransaction() {
        OnStage.theActorInTheSpotlight().attemptsTo(CreatePseTransaction.with(transactionData, omittedFields));
    }

    @Entonces("guarda el id de la transacción creada")
    public void rememberCreatedTransactionId() {
        String transactionId = ResponseField.<String>locatedBy("data.id")
            .answeredBy(OnStage.theActorInTheSpotlight());
        OnStage.theActorInTheSpotlight().remember(CREATED_TRANSACTION_ID, transactionId);
    }

    @Cuando("consulta la transacción PSE creada")
    public void getCreatedPseTransaction() {
        OnStage.theActorInTheSpotlight().attemptsTo(Wait.forMilliseconds(2000));
        String transactionId = OnStage.theActorInTheSpotlight().recall(CREATED_TRANSACTION_ID);
        OnStage.theActorInTheSpotlight().attemptsTo(GetTransactionById.withId(transactionId));
    }

    @Dado("que {word} prepara una transacción NEQUI válida")
    public void actorPreparesAValidNequiTransaction(String actorName) {
        AcceptanceTokens tokens = acceptanceTokensFor(actorName);
        transactionData = NequiTransactionData.validNequiTransaction(tokens.acceptanceToken(), tokens.personalDataToken());
        omittedFields = Set.of();
    }

    @Dado("que {word} prepara una transacción NEQUI inválida con el caso {string}")
    public void actorPreparesAnInvalidNequiTransaction(String actorName, String caseId) {
        actorPreparesAValidNequiTransaction(actorName);
        transactionData = transactionData.withInvalidCase(caseId);
        omittedFields = WompiTransactionData.omittedFieldsFor(caseId);
    }

    @Cuando("consume el servicio de creación de transacción NEQUI")
    public void createNequiTransaction() {
        OnStage.theActorInTheSpotlight().attemptsTo(CreateNequiTransaction.with(transactionData, omittedFields));
    }

    private AcceptanceTokens acceptanceTokensFor(String actorName) {
        OnStage.theActorCalled(actorName).attemptsTo(GetAcceptanceTokens.fromMerchant());
        OnStage.theActorInTheSpotlight().should(
            seeThat(ResponseField.locatedBy("data.presigned_acceptance.acceptance_token"), notNullValue()),
            seeThat(ResponseField.locatedBy("data.presigned_personal_data_auth.acceptance_token"), notNullValue())
        );

        String acceptanceToken = ResponseField.<String>locatedBy("data.presigned_acceptance.acceptance_token")
            .answeredBy(OnStage.theActorInTheSpotlight());
        String personalDataToken = ResponseField.<String>locatedBy("data.presigned_personal_data_auth.acceptance_token")
            .answeredBy(OnStage.theActorInTheSpotlight());
        return new AcceptanceTokens(acceptanceToken, personalDataToken);
    }

    private record AcceptanceTokens(String acceptanceToken, String personalDataToken) {
    }
}
