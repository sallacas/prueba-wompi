package co.com.wompi.automation.tasks.services;

import co.com.wompi.automation.constants.endpoints.WompiEndpoints;
import co.com.wompi.automation.interactions.services.post.PostRequest;
import co.com.wompi.automation.models.NequiTransactionData;
import co.com.wompi.automation.models.RestRequest;
import co.com.wompi.automation.models.WompiTransactionData;
import co.com.wompi.automation.utils.EnvironmentConfig;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.thucydides.model.environment.SystemEnvironmentVariables;
import net.thucydides.model.util.EnvironmentVariables;

public class CreateNequiTransaction implements Task {

    private static final String APPLICATION_JSON = "application/json";
    private final NequiTransactionData transactionData;
    private final Set<String> omittedFields;
    private final EnvironmentVariables environmentVariables;

    public CreateNequiTransaction(NequiTransactionData transactionData) {
        this(transactionData, Set.of());
    }

    public CreateNequiTransaction(NequiTransactionData transactionData, Set<String> omittedFields) {
        this.transactionData = transactionData;
        this.omittedFields = new HashSet<>(omittedFields);
        this.environmentVariables = SystemEnvironmentVariables.createEnvironmentVariables();
    }

    public static CreateNequiTransaction with(WompiTransactionData transactionData) {
        return Tasks.instrumented(CreateNequiTransaction.class, transactionData);
    }

    public static CreateNequiTransaction with(WompiTransactionData transactionData, Set<String> omittedFields) {
        return Tasks.instrumented(CreateNequiTransaction.class, transactionData, omittedFields);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        RestRequest request = RestRequest.builder()
            .url(EnvironmentConfig.value(environmentVariables, "wompi.base.url"))
            .endpoint(WompiEndpoints.TRANSACTIONS.getPath())
            .headers(headers())
            .body(transactionData.toBody(
                omittedFields,
                EnvironmentConfig.value(environmentVariables, "wompi.integrity.key")
            ))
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
}
