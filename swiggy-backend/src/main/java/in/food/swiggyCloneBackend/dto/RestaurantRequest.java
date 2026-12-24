package in.food.swiggyCloneBackend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record RestaurantRequest(

        @NotBlank(message = "Restaurant name is required")
        @Size(max = 255)
        String name,

        @Size(max = 1000)
        String description,

        @NotBlank(message = "FSSAI license is required")
        @Pattern(
                regexp = "^[0-9]{14}$",
                message = "FSSAI license must contain 14 digits"
        )
        String fssaiLicense,

        @NotNull
        @Min(value = 1, message = "Preparation time must be at least 1 minute")
        Integer avgPrepTimeMins,

        @DecimalMin(value = "0.00")
        @Digits(integer = 8, fraction = 2)
        BigDecimal costForTwo,

        @Size(max = 2048)
        String imageUrl,

        @Size(max = 255)
        String cuisine,

        @NotBlank(message = "Street is required")
        @Size(max = 255)
        String street,

        @NotBlank(message = "City is required")
        @Size(max = 255)
        String city,

        @NotBlank(message = "State is required")
        @Size(max = 255)
        String state,

        @NotBlank
        @Pattern(
                regexp = "^[1-9][0-9]{5}$",
                message = "Pincode must contain 6 digits"
        )
        String pincode,

        @DecimalMin("-90")
        @DecimalMax("90")
        @Digits(integer = 3, fraction = 7)
        BigDecimal latitude,

        @DecimalMin("-180")
        @DecimalMax("180")
        @Digits(integer = 3, fraction = 7)
        BigDecimal longitude

) {
}