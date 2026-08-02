package com.example.apigateway.infrastructure.config;

import com.example.apigateway.application.service.CircuitBreakerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Slf4j
@Configuration
public class GatewayRoutingConfig {

    @Value("${service.order-service.url}")
    private String orderServiceUrl;

    @Value("${service.inventory-service.url}")
    private String inventoryServiceUrl;

    @Value("${service.notification-service.url}")
    private String notificationServiceUrl;

    private final RestClient restClient;
    private final CircuitBreakerService circuitBreakerService;

    public GatewayRoutingConfig(CircuitBreakerService circuitBreakerService) {
        this.circuitBreakerService = circuitBreakerService;
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .defaultStatusHandler(status -> true, (req, resp) -> {
                    // Không ném Exception cho HTTP status code (4xx, 5xx), để Gateway chuyển tiếp nguyên vẹn response từ Downstream Service
                })
                .build();
    }


    @Bean
    public RouterFunction<ServerResponse> orderServiceRoute() {
        return route(RequestPredicates.path("/api/v1/orders/**"),
                req -> forwardRequestWithCircuitBreaker(req, orderServiceUrl, "orderServiceCB", "order-service"));
    }

    @Bean
    public RouterFunction<ServerResponse> inventoryServiceRoute() {
        return route(RequestPredicates.path("/api/v1/inventory/**")
                        .or(RequestPredicates.path("/api/v1/products/**")),
                req -> forwardRequestWithCircuitBreaker(req, inventoryServiceUrl, "inventoryServiceCB", "inventory-service"));
    }


    @Bean
    public RouterFunction<ServerResponse> notificationServiceRoute() {
        return route(RequestPredicates.path("/api/v1/notifications/**"),
                req -> forwardRequestWithCircuitBreaker(req, notificationServiceUrl, "notificationServiceCB", "notification-service"));
    }

    private ServerResponse forwardRequestWithCircuitBreaker(ServerRequest request, String baseUrl, String cbName, String serviceName) {
        return circuitBreakerService.execute(
                cbName,
                () -> forwardRequest(request, baseUrl),
                () -> buildFallbackResponse(serviceName)
        );
    }

    private ServerResponse forwardRequest(ServerRequest request, String baseUrl) {
        String targetUrl = baseUrl + request.uri().getPath() + (request.uri().getQuery() != null ? "?" + request.uri().getQuery() : "");

        byte[] bodyBytes = new byte[0];
        try {
            bodyBytes = request.body(byte[].class);
        } catch (Exception e) {
            log.debug("Request has no body or body could not be read: {}", e.getMessage());
        }

        RestClient.RequestBodySpec requestSpec = restClient.method(request.method())
                .uri(targetUrl)
                .headers(headers -> headers.addAll(request.headers().asHttpHeaders()));

        if (bodyBytes.length > 0) {
            requestSpec.body(bodyBytes);
        }

        ResponseEntity<byte[]> response = requestSpec.retrieve().toEntity(byte[].class);

        return ServerResponse.status(response.getStatusCode())
                .headers(headers -> {
                    response.getHeaders().forEach((headerName, headerValues) -> {
                        if (!headerName.equalsIgnoreCase("Transfer-Encoding")
                                && !headerName.equalsIgnoreCase("Content-Length")
                                && !headerName.equalsIgnoreCase("Connection")) {
                            headers.addAll(headerName, headerValues);
                        }
                    });
                })
                .body(response.getBody() != null ? response.getBody() : new byte[0]);

    }

    private ServerResponse buildFallbackResponse(String serviceName) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        body.put("error", "Service Unavailable");
        body.put("message", "Service temporarily unavailable");
        body.put("service", serviceName);
        body.put("timestamp", LocalDateTime.now().toString());

        return ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
