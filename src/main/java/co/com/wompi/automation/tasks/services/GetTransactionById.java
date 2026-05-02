package co.com.wompi.automation.tasks.services;

import co.com.wompi.automation.constants.endpoints.WompiEndpoints;
import co.com.wompi.automation.interactions.services.get.GetRequest;
import co.com.wompi.automation.models.RestRequest;
import co.com.wompi.automation.utils.EnvironmentConfig;
import java.util.Map;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.thucydides.model.environment.SystemEnvironmentVariables;
import net.thucydides.model.util.EnvironmentVariables;

public class GetTransactionById implements Task {

    private static final String APPLICATION_JSON = "application/json";
    private final String transactionId;
    private final EnvironmentVariables environmentVariables;

    public GetTransactionById(String transactionId) {
        this.transactionId = transactionId;
        this.environmentVariables = SystemEnvironmentVariables.createEnvironmentVariables();
    }

    public static GetTransactionById withId(String transactionId) {
        return Tasks.instrumented(GetTransactionById.class, transactionId);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        RestRequest request = RestRequest.builder()
            .url(EnvironmentConfig.value(environmentVariables, "wompi.base.url"))
            .endpoint(WompiEndpoints.TRANSACTION_BY_ID.getPath())
            .headers(headers())
            .pathParams(Map.of("transactionId", transactionId))
            .build();

        actor.attemptsTo(GetRequest.using(request));
    }

    private Map<String, Object> headers() {
        return Map.of(
            "Authorization", "Bearer " + EnvironmentConfig.value(environmentVariables, "wompi.public.key"),
            "Accept", APPLICATION_JSON
        );
    }
}
