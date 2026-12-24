package in.food.swiggyCloneBackend.dto;

import in.food.swiggyCloneBackend.enums.ApprovalStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminRestaurantResponse(

        Long restaurantId,
        String name,
        String description,
        String fssaiLicense,
        String cuisine,
        Integer avgPrepTimeMins,
        BigDecimal costForTwo,
        String imageUrl,

        Long ownerId,
        String ownerName,

        String city,

        ApprovalStatus approvalStatus,
        String rejectionReason,
        boolean open,

        LocalDateTime createdAt

) {
}