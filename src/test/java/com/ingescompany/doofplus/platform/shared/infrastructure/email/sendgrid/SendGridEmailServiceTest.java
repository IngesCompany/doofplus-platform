package com.ingescompany.doofplus.platform.shared.infrastructure.email.sendgrid;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Tests the SendGrid adapter against a local HTTP server that answers like the SendGrid Mail Send API.
 */
class SendGridEmailServiceTest {

    private HttpServer server;
    private final List<String> requests = new ArrayList<>();
    private String authorizationHeader;
    private int status = 202;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v3/mail/send", exchange -> {
            authorizationHeader = exchange.getRequestHeaders().getFirst("Authorization");
            requests.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(status, -1);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private SendGridEmailService service(String apiKey, String fromEmail) {
        var restClient = RestClient.builder().baseUrl("http://localhost:" + server.getAddress().getPort()).build();
        return new SendGridEmailService(restClient, apiKey, fromEmail);
    }

    @Test
    void aConfiguredServiceShouldPostTheEmailWithTheApiKey() {
        service("test-key", "team@example.com").send("member@example.com", "Invitation", "Hello");

        assertThat(authorizationHeader).isEqualTo("Bearer test-key");
        assertThat(requests).singleElement().satisfies(body -> assertThat(body)
                .contains("member@example.com", "team@example.com", "Invitation", "Hello"));
    }

    @Test
    void aServiceWithoutApiKeyShouldOnlyLogTheEmail() {
        service("", "team@example.com").send("member@example.com", "Invitation", "Hello");

        assertThat(requests).isEmpty();
    }

    @Test
    void aFailureOfSendGridShouldNotBeThrown() {
        status = 500;

        assertThatCode(() -> service("test-key", "team@example.com").send("member@example.com", "Invitation", "Hello"))
                .doesNotThrowAnyException();
        assertThat(requests).hasSize(1);
    }

    @Test
    void anEmptyRecipientShouldNotBeSent() {
        service("test-key", "team@example.com").send(" ", "Invitation", "Hello");

        assertThat(requests).isEmpty();
    }
}
