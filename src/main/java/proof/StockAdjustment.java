package proof;

import jakarta.validation.constraints.NotNull;

/** {@code delta} is added to the stock; negative to take stock out. */
public record StockAdjustment(@NotNull Integer delta) {
}
