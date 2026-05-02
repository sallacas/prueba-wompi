package co.com.wompi.automation.interactions;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;

public class Wait implements Interaction {

    private final long milliseconds;

    public Wait(long milliseconds) {
        this.milliseconds = milliseconds;
    }

    public static Wait forMilliseconds(long milliseconds) {
        return Tasks.instrumented(Wait.class, milliseconds);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

