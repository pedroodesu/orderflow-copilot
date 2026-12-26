package io.github.pedroodesu.copilot.erp;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/** Calls the ERP REST API. It never touches the database. */
@Component
public class ErpClient {

    /** Renew a little before the token really expires. */
    private static final long EXPIRY_MARGIN_SECONDS = 60;

    private final RestClient http;
    private final ErpProperties properties;
    private String token;
    private Instant expiresAt = Instant.MIN;

    @Autowired
    public ErpClient(ErpProperties properties) {
        this(RestClient.builder(), properties);
    }

    ErpClient(RestClient.Builder builder, ErpProperties properties) {
        this.http = builder.baseUrl(properties.baseUrl()).build();
        this.properties = properties;
    }

    public List<OrderSummary> listOrders() {
        return withRetry(() -> request("/api/orders", Map.of())
                .body(new ParameterizedTypeReference<List<OrderSummary>>() {
                }));
    }

    /** Returns the ERP response as it is, for reads that need no processing here. */
    public String getJson(String path, Map<String, ?> query) {
        return withRetry(() -> request(path, query).body(String.class));
    }

    /** Changes data in the ERP. Call it only after the user approved. */
    public String post(String path, Object body, Object... pathVariables) {
        try {
            // A 401 means nothing was executed, so trying again is safe
            return withRetry(() -> {
                String bearer = token();
                RestClient.RequestBodySpec request = http.post()
                        .uri(path, pathVariables)
                        .headers(headers -> headers.setBearerAuth(bearer));
                if (body != null) {
                    request.contentType(MediaType.APPLICATION_JSON).body(body);
                }
                return request.retrieve().body(String.class);
            });
        } catch (HttpClientErrorException e) {
            throw new IllegalStateException("The ERP refused the action: " + reason(e), e);
        }
    }

    public String username() {
        return properties.username();
    }

    private static String reason(HttpClientErrorException e) {
        return switch (e.getStatusCode().value()) {
            case 400 -> "invalid data, unknown customer or product, or amount above the balance";
            case 403 -> "the role of this user is not allowed to do it";
            case 404 -> "order or invoice not found";
            case 409 -> "the current status does not allow it";
            default -> "HTTP " + e.getStatusCode().value();
        };
    }

    private <T> T withRetry(Supplier<T> call) {
        try {
            return call.get();
        } catch (HttpClientErrorException.Unauthorized e) {
            // The ERP may have restarted with another secret: sign in again, once
            expiresAt = Instant.MIN;
            return call.get();
        }
    }

    private RestClient.ResponseSpec request(String path, Map<String, ?> query) {
        String bearer = token();
        return http.get()
                .uri(builder -> {
                    builder.path(path);
                    // Values go in as variables, so they are always encoded
                    query.keySet().forEach(name -> builder.queryParam(name, "{" + name + "}"));
                    return builder.build(query);
                })
                .headers(headers -> headers.setBearerAuth(bearer))
                .retrieve();
    }

    private synchronized String token() {
        if (Instant.now().isBefore(expiresAt)) {
            return token;
        }
        if (properties.password() == null || properties.password().isBlank()) {
            throw new IllegalStateException("Set the ORDERFLOW_PASSWORD environment variable");
        }
        Login login = http.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", properties.username(), "password", properties.password()))
                .retrieve()
                .body(Login.class);
        token = login.token();
        expiresAt = Instant.now().plusSeconds(login.expiresInSeconds() - EXPIRY_MARGIN_SECONDS);
        return token;
    }

    private record Login(String token, long expiresInSeconds) {
    }
}
