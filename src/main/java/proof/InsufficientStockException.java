package proof;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String sku, int available, int requested) {
        super("Cannot take " + requested + " of " + sku + ": only " + available + " in stock");
    }
}
