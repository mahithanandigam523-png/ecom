package com.mahitha.ecom.order;

import java.net.URI;
import java.time.Duration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final RestTemplate restTemplate;
    private final URI functionUri;
    private final ObjectMapper objectMapper;

    public OrderController(
            @Value("${app.orders.function-url}") String functionUrl) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(15));

        this.restTemplate = new RestTemplate(requestFactory);
        this.functionUri = URI.create(functionUrl);
        this.objectMapper = new ObjectMapper();
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody OrderRequest request) {

        if (request == null || isBlank(request.orderId()) || isBlank(request.email())) {
            log.warn("[order] invalid request payload: {}", request);
            return ResponseEntity.badRequest().body("orderId and email are required");
        }

        log.info("[order] forwarding request to function");

        try {
            String payload = objectMapper.writeValueAsString(request);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(functionUri, entity, String.class);

            log.info("[order] function response status={}, body={}",
                    response.getStatusCode(), response.getBody());

            return ResponseEntity.status(response.getStatusCode())
                    .body(response.getBody());

        } catch (RestClientResponseException ex) {
            log.warn("[order] function error status={}, body={}",
                    ex.getStatusCode(), ex.getResponseBodyAsString());

            return ResponseEntity.status(ex.getStatusCode())
                    .body(ex.getResponseBodyAsString());

        } catch (JsonProcessingException ex) {
            log.error("[order] payload serialization failed", ex);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Order processing unavailable");

        } catch (Exception ex) {
            log.error("[order] function call failed", ex);

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Order processing unavailable");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
