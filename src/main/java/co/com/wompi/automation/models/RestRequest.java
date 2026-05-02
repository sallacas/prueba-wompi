package co.com.wompi.automation.models;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestRequest {
    private String url;
    private String endpoint;
    private Map<String, Object> headers;
    private Map<String, Object> pathParams;
    private Map<String, Object> queryParams;
    private Object body;
}
