package co.com.wompi.automation.steps;

import co.com.wompi.automation.questions.ResponseBody;
import co.com.wompi.automation.questions.ResponseField;
import co.com.wompi.automation.questions.ResponseStatusCode;
import io.cucumber.java.Before;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class GeneralSteps {

    @Before
    public void setTheStage() {
        OnStage.setTheStage(new OnlineCast());
    }

    @Entonces("debería recibir el código de respuesta {int}")
    public void shouldReceiveResponseStatusCode(Integer statusCode) {
        OnStage.theActorInTheSpotlight().should(seeThat(ResponseStatusCode.received(), equalTo(statusCode)));
    }

    @Entonces("la respuesta debería contener el campo {string}")
    public void responseShouldContainField(String jsonPath) {
        OnStage.theActorInTheSpotlight().should(seeThat(ResponseField.locatedBy(jsonPath), notNullValue()));
    }

    @Entonces("el campo {string} debería ser {string}")
    public void fieldShouldBe(String jsonPath, String expectedValue) {
        OnStage.theActorInTheSpotlight().should(seeThat(ResponseField.locatedBy(jsonPath), equalTo(expectedValue)));
    }

    @Entonces("la respuesta debería contener el mensaje {string}")
    public void responseShouldContainMessage(String expectedMessage) {
        OnStage.theActorInTheSpotlight().should(seeThat(ResponseBody.received(), containsString(expectedMessage)));
    }
}
