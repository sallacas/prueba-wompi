package co.com.wompi.automation.interactions.services.delete;

import co.com.wompi.automation.models.RestRequest;
import co.com.wompi.automation.utils.RestSpecificationBuilder;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.abilities.CallAnApi;
import net.serenitybdd.screenplay.rest.interactions.Delete;

public class DeleteRequest implements Interaction {

    private final RestRequest request;

    public DeleteRequest(RestRequest request) {
        this.request = request;
    }

    public static Performable using(RestRequest request) {
        return Tasks.instrumented(DeleteRequest.class, request);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        if (CallAnApi.as(actor) == null) {
            actor.can(CallAnApi.at(request.getUrl()));
        }

        actor.attemptsTo(
            Delete.from(request.getEndpoint())
                .with(specification -> RestSpecificationBuilder.from(specification, request))
        );
    }
}
