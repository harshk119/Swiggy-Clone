package in.food.swiggyCloneBackend.dto;

import in.food.swiggyCloneBackend.enums.AccountStatus;
import java.time.LocalDateTime;

public record PartnerResponse(

        Long partnerId,
        String name,
        String email,
        String phone,
        String vehicleNumber,
        AccountStatus status,
        boolean available,
        LocalDateTime createdAt

) {
}