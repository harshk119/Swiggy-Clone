package in.food.swiggyCloneBackend.dto;

import jakarta.validation.constraints.*;

public record PartnerUpdateRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 255)
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Phone number is required")
        @Pattern(
                regexp = "^[0-9]{10}$",
                message = "Phone number must contain 10 digits"
        )
        String phone,

        @NotBlank(message = "Vehicle number is required")
        @Size(max = 20)
        String vehicleNumber

) {
}