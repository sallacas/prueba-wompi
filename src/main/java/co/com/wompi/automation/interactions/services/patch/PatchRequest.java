package co.com.wompi.automation.interactions.services.patch;

import co.com.wompi.automation.models.RestRequest;
import co.com.wompi.automation.utils.RestSpecificationBuilder;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.abilities.CallAnApi;
import net.serenitybdd.screenplay.rest.interactions.Patch;

public class PatchRequest implements Interaction {

    private final RestRequest request;

    public PatchRequest(RestRequest request) {
        this.request = request;
    }

    public static Performable using(RestRequest request) {
        return Tasks.instrumented(PatchRequest.class, request);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        if (CallAnApi.as(actor) == null) {
            actor.can(CallAnApi.at(request.getUrl()));
        }

        actor.attemptsTo(
            Patch.to(request.getEndpoint())
                .with(specification -> RestSpecificationBuilder.from(specification, request))
        );
    }
}
