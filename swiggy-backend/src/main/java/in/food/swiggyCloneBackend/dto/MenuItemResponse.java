package in.food.swiggyCloneBackend.dto;

import java.math.BigDecimal;

public record MenuItemResponse(

        Long menuItemId,
        Long restaurantId,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        BigDecimal price,
        String imageUrl,
        boolean vegetarian,
        boolean available

) {
}