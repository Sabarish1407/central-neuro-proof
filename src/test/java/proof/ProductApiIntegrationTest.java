package proof;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductApiIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void aProductCanBeCreatedReadAndItsStockAdjusted() {
        ResponseEntity<ProductResponse> created = rest.postForEntity("/api/products",
                new ProductRequest("IT-1", "Stapler", new BigDecimal("7.25"), 4), ProductResponse.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long id = created.getBody().id();

        assertThat(rest.getForObject("/api/products/" + id, ProductResponse.class).name()).isEqualTo("Stapler");

        rest.put("/api/products/" + id + "/stock", Map.of("delta", -3));
        assertThat(rest.getForObject("/api/products/" + id, ProductResponse.class).stock()).isEqualTo(1);
    }

    @Test
    void aRequestWithAnUnknownFieldIsRejected() {
        ResponseEntity<String> answer = rest.postForEntity("/api/products",
                Map.of("sku", "IT-2", "name", "Clip", "price", 1.10, "stock", 3, "colour", "red"), String.class);
        assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void theHealthEndpointIsUp() {
        assertThat(rest.getForObject("/actuator/health", String.class)).contains("\"status\":\"UP\"");
    }

    @Test
    void theApiPublishesItsOpenApiDocument() {
        ResponseEntity<String> docs = rest.getForEntity("/v3/api-docs", String.class);
        assertThat(docs.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(docs.getBody()).contains("\"openapi\"").contains("/api/products");
    }
}
