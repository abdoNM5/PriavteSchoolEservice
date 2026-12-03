package ma.ecole.gateway;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SchoolGatewayApplicationTests {
    private static final HttpServer BACKEND = startBackend();

    @Autowired private TestRestTemplate client;

    @DynamicPropertySource
    static void backendUrl(DynamicPropertyRegistry properties) {
        properties.add("SCHOOL_API_URL", () -> "http://127.0.0.1:" + BACKEND.getAddress().getPort());
    }

    @AfterAll
    static void stopBackend() {
        BACKEND.stop(0);
    }

    @Test
    void forwardsMethodBearerHeaderAndApiPath() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth("gateway-test-token");
        headers.setContentType(MediaType.APPLICATION_JSON);

        var response = client.exchange("/api/v1/teacher/courses/4/material", HttpMethod.PUT,
                new HttpEntity<>("{\"sections\":[]}", headers), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(
                "PUT /api/v1/teacher/courses/4/material Bearer gateway-test-token {\"sections\":[]}");
        assertThat(client.getForEntity("/outside-the-api", String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    private static HttpServer startBackend() {
        try {
            var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/v1/teacher/courses/4/material", exchange -> {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String result = exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath() + " "
                        + exchange.getRequestHeaders().getFirst("Authorization") + " " + body;
                byte[] response = result.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
                exchange.sendResponseHeaders(200, response.length);
                try (var output = exchange.getResponseBody()) {
                    output.write(response);
                }
            });
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot start test backend", ex);
        }
    }
}
