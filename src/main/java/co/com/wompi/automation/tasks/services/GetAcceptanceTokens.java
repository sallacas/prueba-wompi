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

public class GetAcceptanceTokens implements Task {

    private final EnvironmentVariables environmentVariables;

    public GetAcceptanceTokens() {
        this.environmentVariables = SystemEnvironmentVariables.createEnvironmentVariables();
    }

    public static GetAcceptanceTokens fromMerchant() {
        return Tasks.instrumented(GetAcceptanceTokens.class);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        RestRequest request = RestRequest.builder()
            .url(EnvironmentConfig.value(environmentVariables, "wompi.base.url"))
            .endpoint(WompiEndpoints.MERCHANTS.getPath())
            .pathParams(Map.of("publicKey", EnvironmentConfig.value(environmentVariables, "wompi.public.key")))
            .build();

        actor.attemptsTo(GetRequest.using(request));
    }
}
