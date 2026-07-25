package com.example.apigateway.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class GatewayRoutingConfig {

    private final RestClient restClient = RestClient.create();

    @Bean
    public RouterFunction<ServerResponse> orderServiceRoute() {
        return route(RequestPredicates.path("/api/v1/orders/**"), req -> forwardRequest(req, "http://localhost:8081"));
    }

    @Bean
    public RouterFunction<ServerResponse> inventoryServiceRoute() {
        return route(RequestPredicates.path("/api/v1/inventory/**"), req -> forwardRequest(req, "http://localhost:8082"));
    }

    @Bean
    public RouterFunction<ServerResponse> notificationServiceRoute() {
        return route(RequestPredicates.path("/api/v1/notifications/**"), req -> forwardRequest(req, "http://localhost:8083"));
    }

    private ServerResponse forwardRequest(ServerRequest request, String baseUrl) {
        try {
            String targetUrl = baseUrl + request.uri().getPath() + (request.uri().getQuery() != null ? "?" + request.uri().getQuery() : "");

            byte[] bodyBytes = new byte[0];
            try {
                bodyBytes = request.body(byte[].class);
            } catch (Exception ignored) {
            }

            RestClient.RequestBodySpec requestSpec = restClient.method(request.method())
                    .uri(targetUrl)
                    .headers(headers -> headers.addAll(request.headers().asHttpHeaders()));

            if (bodyBytes.length > 0) {
                requestSpec.body(bodyBytes);
            }

            ResponseEntity<byte[]> response = requestSpec.retrieve().toEntity(byte[].class);

            return ServerResponse.status(response.getStatusCode())
                    .headers(headers -> headers.addAll(response.getHeaders()))
                    .body(response.getBody() != null ? response.getBody() : new byte[0]);
        } catch (Exception e) {
            return ServerResponse.status(500).body("Gateway Proxy Error: " + e.getMessage());
        }
    }
}
