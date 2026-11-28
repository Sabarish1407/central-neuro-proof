package proof;

import java.math.BigDecimal;

public record ProductResponse(Long id, String sku, String name, BigDecimal price, int stock) {

    static ProductResponse of(Product p) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getPrice(), p.getStock());
    }
}
