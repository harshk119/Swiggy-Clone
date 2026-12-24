package in.food.swiggyCloneBackend.dto;

import jakarta.validation.constraints.NotNull;

public record RestaurantOpenRequest(

        @NotNull(message = "Open status is required")
        Boolean open

) {
}