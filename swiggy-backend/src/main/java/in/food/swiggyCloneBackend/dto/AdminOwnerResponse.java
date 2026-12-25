package in.food.swiggyCloneBackend.dto;

import in.food.swiggyCloneBackend.enums.AccountStatus;
import in.food.swiggyCloneBackend.enums.ApprovalStatus;

import java.time.LocalDateTime;

public record AdminOwnerResponse(

        Long ownerId,
        String name,
        String email,
        String phone,
        AccountStatus status,

        Long restaurantId,
        String restaurantName,
        ApprovalStatus restaurantApprovalStatus,

        LocalDateTime createdAt

) {
}