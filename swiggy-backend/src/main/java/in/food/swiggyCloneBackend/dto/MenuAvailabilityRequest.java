package in.food.swiggyCloneBackend.dto;

import jakarta.validation.constraints.NotNull;

public record MenuAvailabilityRequest(

        @NotNull(message = "Availability is required")
        Boolean available

) {
}