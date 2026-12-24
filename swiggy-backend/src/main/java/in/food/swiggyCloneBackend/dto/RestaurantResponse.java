package in.food.swiggyCloneBackend.dto;

import in.food.swiggyCloneBackend.enums.ApprovalStatus;
import java.math.BigDecimal;

public record RestaurantResponse(

        Long restaurantId,
        String name,
        String description,
        String fssaiLicense,
        Integer avgPrepTimeMins,
        BigDecimal costForTwo,
        String imageUrl,
        String cuisine,
        ApprovalStatus approvalStatus,
        String rejectionReason,
        boolean open,

        String street,
        String city,
        String state,
        String pincode,
        BigDecimal latitude,
        BigDecimal longitude

) {
}