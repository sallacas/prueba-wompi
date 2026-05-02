package co.com.wompi.automation.tasks.services;

import co.com.wompi.automation.constants.endpoints.WompiEndpoints;
import co.com.wompi.automation.interactions.services.post.PostRequest;
import co.com.wompi.automation.models.RestRequest;
import co.com.wompi.automation.models.WompiTransactionData;
import co.com.wompi.automation.utils.EnvironmentConfig;
import co.com.wompi.automation.utils.IntegritySignatureGenerator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.thucydides.model.environment.SystemEnvironmentVariables;
import net.thucydides.model.util.EnvironmentVariables;

public class CreatePseTransaction implements Task {

    private static final String APPLICATION_JSON = "application/json";
    private final WompiTransactionData transactionData;
    private final EnvironmentVariables environmentVariables;

    public CreatePseTransaction(WompiTransactionData transactionData) {
        this.transactionData = transactionData;
        this.environmentVariables = SystemEnvironmentVariables.createEnvironmentVariables();
    }

    public static CreatePseTransaction with(WompiTransactionData transactionData) {
        return Tasks.instrumented(CreatePseTransaction.class, transactionData);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        RestRequest request = RestRequest.builder()
            .url(EnvironmentConfig.value(environmentVariables, "wompi.base.url"))
            .endpoint(WompiEndpoints.TRANSACTIONS.getPath())
            .headers(headers())
            .body(body())
            .build();

        actor.attemptsTo(PostRequest.using(request));
    }

    private Map<String, Object> headers() {
        return Map.of(
            "Authorization", "Bearer " + EnvironmentConfig.value(environmentVariables, "wompi.private.key"),
            "Content-Type", APPLICATION_JSON,
            "Accept", APPLICATION_JSON
        );
    }

    private Map<String, Object> body() {
        Map<String, Object> paymentMethod = new LinkedHashMap<>();
        paymentMethod.put("type", "PSE");
        paymentMethod.put("user_type", transactionData.getUserType());
        paymentMethod.put("user_legal_id_type", transactionData.getUserLegalIdType());
        paymentMethod.put("user_legal_id", transactionData.getUserLegalId());
        paymentMethod.put("financial_institution_code", transactionData.getFinancialInstitutionCode());
        paymentMethod.put("payment_description", transactionData.getPaymentDescription());
        paymentMethod.put("phone_number", transactionData.getPhoneNumber());

        Map<String, Object> transactionBody = new LinkedHashMap<>();
        transactionBody.put("acceptance_token", transactionData.getAcceptanceToken());
        transactionBody.put("accept_personal_auth", transactionData.getAcceptPersonalAuth());
        transactionBody.put("amount_in_cents", transactionData.getAmountInCents());
        transactionBody.put("currency", transactionData.getCurrency());
        transactionBody.put("signature", signature());
        transactionBody.put("customer_email", transactionData.getCustomerEmail());
        transactionBody.put("reference", transactionData.getReference());
        transactionBody.put("payment_method_type", "PSE");
        transactionBody.put("payment_method", paymentMethod);
        transactionBody.put("redirect_url", transactionData.getRedirectUrl());
        return transactionBody;
    }

    private String signature() {
        if (transactionData.getSignature() != null && !transactionData.getSignature().isBlank()) {
            return transactionData.getSignature();
        }

        return IntegritySignatureGenerator.generate(
            transactionData.getReference(),
            transactionData.getAmountInCents(),
            transactionData.getCurrency(),
            EnvironmentConfig.value(environmentVariables, "wompi.integrity.key")
        );
    }
}
