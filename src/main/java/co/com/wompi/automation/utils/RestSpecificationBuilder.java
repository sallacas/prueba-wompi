package co.com.wompi.automation.utils;

import co.com.wompi.automation.models.RestRequest;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

public class RestSpecificationBuilder {

    private RestSpecificationBuilder() {
    }

    public static RequestSpecification from(RequestSpecification specification, RestRequest request) {
        RequestSpecification configuredSpecification = specification.relaxedHTTPSValidation();
        applyMap(configuredSpecification::headers, request.getHeaders());
        applyMap(configuredSpecification::pathParams, request.getPathParams());
        applyMap(configuredSpecification::queryParams, request.getQueryParams());

        if (request.getBody() != null) {
            configuredSpecification.body(request.getBody());
        }

        return configuredSpecification;
    }

    private static void applyMap(MapConsumer consumer, Map<String, Object> values) {
        if (values != null && !values.isEmpty()) {
            consumer.accept(values);
        }
    }

    @FunctionalInterface
    private interface MapConsumer {
        void accept(Map<String, ?> values);
    }
}
