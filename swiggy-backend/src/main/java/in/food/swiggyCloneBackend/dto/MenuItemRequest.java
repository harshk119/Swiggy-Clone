package in.food.swiggyCloneBackend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record MenuItemRequest(

        @NotNull(message = "Category is required")
        @Positive
        Long categoryId,

        @NotBlank(message = "Item name is required")
        @Size(max = 255)
        String name,

        @Size(max = 1000)
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(
                value = "0.01",
                message = "Price must be at least 0.01"
        )
        @Digits(integer = 8, fraction = 2)
        BigDecimal price,

        @Size(max = 2048)
        String imageUrl,

        @NotNull(message = "Vegetarian status is required")
        Boolean vegetarian

) {
}