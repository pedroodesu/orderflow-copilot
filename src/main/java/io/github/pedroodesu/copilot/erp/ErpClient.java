package io.github.pedroodesu.copilot.erp;

import java.time.Instant;
import java.util.List;
import java.util.Map;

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
        try {
            return getOrders();
        } catch (HttpClientErrorException.Unauthorized e) {
            // The ERP may have restarted with another secret: sign in again, once
            expiresAt = Instant.MIN;
            return getOrders();
        }
    }

    private List<OrderSummary> getOrders() {
        String bearer = token();
        return http.get()
                .uri("/api/orders")
                .headers(headers -> headers.setBearerAuth(bearer))
                .retrieve()
                .body(new ParameterizedTypeReference<List<OrderSummary>>() {
                });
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
