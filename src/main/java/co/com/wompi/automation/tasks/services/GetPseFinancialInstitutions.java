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

public class GetPseFinancialInstitutions implements Task {

    private final EnvironmentVariables environmentVariables;

    public GetPseFinancialInstitutions() {
        this.environmentVariables = SystemEnvironmentVariables.createEnvironmentVariables();
    }

    public static GetPseFinancialInstitutions availableInWompi() {
        return Tasks.instrumented(GetPseFinancialInstitutions.class);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        RestRequest request = RestRequest.builder()
            .url(EnvironmentConfig.value(environmentVariables, "wompi.base.url"))
            .endpoint(WompiEndpoints.PSE_FINANCIAL_INSTITUTIONS.getPath())
            .headers(Map.of(
                "Authorization", "Bearer " + EnvironmentConfig.value(environmentVariables, "wompi.public.key"),
                "Accept", "application/json"
            ))
            .build();

        actor.attemptsTo(GetRequest.using(request));
    }
}
