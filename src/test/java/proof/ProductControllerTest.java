package proof;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @MockitoBean
    private ProductService service;

    @Test
    void aValidProductIsCreated() throws Exception {
        when(service.create(any())).thenReturn(new Product("SKU-1", "Pen", new BigDecimal("1.50"), 10));

        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ProductRequest("SKU-1", "Pen", new BigDecimal("1.50"), 10))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("SKU-1"));
    }

    @Test
    void aProductWithoutASkuIsRejected() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pen\",\"price\":1.50,\"stock\":10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anUnknownProductIsNotFound() throws Exception {
        when(service.get(99L)).thenThrow(new ProductNotFoundException(99L));

        mvc.perform(get("/api/products/99")).andExpect(status().isNotFound());
    }

    @Test
    void takingTooMuchStockIsUnprocessable() throws Exception {
        when(service.adjustStock(eq(1L), eq(-50))).thenThrow(new InsufficientStockException("SKU-1", 10, 50));

        mvc.perform(put("/api/products/1/stock").contentType(MediaType.APPLICATION_JSON).content("{\"delta\":-50}"))
                .andExpect(status().isUnprocessableEntity());
    }
}
