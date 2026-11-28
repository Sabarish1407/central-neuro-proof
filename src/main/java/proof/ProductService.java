package proof;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    @Transactional
    public Product create(ProductRequest request) {
        if (products.existsBySku(request.sku())) {
            throw new ProductConflictException("A product with SKU " + request.sku() + " already exists");
        }
        return products.save(new Product(request.sku(), request.name(), request.price(), request.stock()));
    }

    @Transactional(readOnly = true)
    public Product get(Long id) {
        return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Product> list() {
        return products.findAll();
    }

    /** Adds {@code delta} to the stock (negative to take out); the stock can never go below zero. */
    @Transactional
    public Product adjustStock(Long id, int delta) {
        Product product = get(id);
        int next = product.getStock() + delta;
        if (next < 0) {
            throw new InsufficientStockException(product.getSku(), product.getStock(), -delta);
        }
        product.setStock(next);
        return product;
    }
}
