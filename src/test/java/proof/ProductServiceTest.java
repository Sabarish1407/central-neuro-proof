package proof;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ProductServiceTest {

    private final ProductRepository repository = Mockito.mock(ProductRepository.class);
    private final ProductService service = new ProductService(repository);

    @Test
    void addingStockIncreasesIt() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Product("SKU-1", "Pen", new BigDecimal("1.50"), 10)));

        assertThat(service.adjustStock(1L, 5).getStock()).isEqualTo(15);
    }

    @Test
    void takingStockOutDecreasesIt() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Product("SKU-1", "Pen", new BigDecimal("1.50"), 10)));

        assertThat(service.adjustStock(1L, -4).getStock()).isEqualTo(6);
    }

    @Test
    void stockNeverGoesBelowZero() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Product("SKU-1", "Pen", new BigDecimal("1.50"), 3)));

        assertThatThrownBy(() -> service.adjustStock(1L, -4)).isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("only 3 in stock");
    }

    @Test
    void aDuplicateSkuIsRefused() {
        when(repository.existsBySku("SKU-1")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new ProductRequest("SKU-1", "Pen", new BigDecimal("1.50"), 1)))
                .isInstanceOf(ProductConflictException.class);
    }

    @Test
    void aNewProductIsSaved() {
        when(repository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));

        Product created = service.create(new ProductRequest("SKU-2", "Notebook", new BigDecimal("3.20"), 7));

        assertThat(created.getSku()).isEqualTo("SKU-2");
        assertThat(created.getStock()).isEqualTo(7);
    }
}
