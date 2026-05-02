package co.com.wompi.automation.questions;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.rest.questions.LastResponse;

public class ResponseField<T> implements Question<T> {

    private final String jsonPath;

    public ResponseField(String jsonPath) {
        this.jsonPath = jsonPath;
    }

    public static <T> ResponseField<T> locatedBy(String jsonPath) {
        return new ResponseField<>(jsonPath);
    }

    @Override
    public T answeredBy(Actor actor) {
        return LastResponse.received().answeredBy(actor).jsonPath().get(jsonPath);
    }
}
