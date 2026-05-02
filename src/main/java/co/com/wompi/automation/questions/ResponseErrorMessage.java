package co.com.wompi.automation.questions;

public class ResponseErrorMessage extends ResponseField<String> {

    public ResponseErrorMessage() {
        super("error.messages[0]");
    }

    public static ResponseErrorMessage received() {
        return new ResponseErrorMessage();
    }
}
