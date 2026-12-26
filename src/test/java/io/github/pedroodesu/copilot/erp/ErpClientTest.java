package io.github.pedroodesu.copilot.erp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ErpClientTest {

    private static final String LOGIN = "http://erp/api/auth/login";
    private static final String ORDERS = "http://erp/api/orders";
    private static final String ONE_ORDER = """
            [{"orderNumber":"SO-1001","customerName":"Acme","status":"BOOKED",
              "orderDate":"2026-12-01","totalAmount":2500.00}]""";

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

    @Test
    void signsInOnceAndReusesTheToken() {
        ErpClient client = client("secret");
        expectLogin("first");
        expectOrders("first");
        expectOrders("first");

        assertEquals("SO-1001", client.listOrders().get(0).orderNumber());
        client.listOrders();
        server.verify();
    }

    @Test
    void signsInAgainWhenTheTokenIsRejected() {
        ErpClient client = client("secret");
        expectLogin("old");
        server.expect(once(), requestTo(ORDERS)).andRespond(withUnauthorizedRequest());
        expectLogin("new");
        expectOrders("new");

        assertEquals(1, client.listOrders().size());
        server.verify();
    }

    @Test
    void asksForThePasswordWhenItIsMissing() {
        assertThrows(IllegalStateException.class, client("")::listOrders);
    }

    @Test
    void encodesQueryValues() {
        ErpClient client = client("secret");
        expectLogin("first");
        server.expect(once(), requestTo("http://erp/api/audit?entityId=A%26B"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertEquals("[]", client.getJson("/api/audit", Map.of("entityId", "A&B")));
        server.verify();
    }

    @Test
    void explainsWhyTheErpRefusedAnAction() {
        ErpClient client = client("secret");
        expectLogin("first");
        server.expect(once(), requestTo("http://erp/api/orders/SO-1/ship"))
                .andRespond(withStatus(HttpStatus.CONFLICT));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> client.post("/api/orders/{orderNumber}/ship", null, "SO-1"));
        assertTrue(error.getMessage().contains("status"));
        server.verify();
    }

    private ErpClient client(String password) {
        return new ErpClient(builder, new ErpProperties("http://erp", "auditor", password));
    }

    private void expectLogin(String token) {
        server.expect(once(), requestTo(LOGIN)).andRespond(withSuccess(
                "{\"token\":\"" + token + "\",\"tokenType\":\"Bearer\",\"expiresInSeconds\":3600}",
                MediaType.APPLICATION_JSON));
    }

    private void expectOrders(String token) {
        server.expect(once(), requestTo(ORDERS))
                .andExpect(header("Authorization", "Bearer " + token))
                .andRespond(withSuccess(ONE_ORDER, MediaType.APPLICATION_JSON));
    }
}
