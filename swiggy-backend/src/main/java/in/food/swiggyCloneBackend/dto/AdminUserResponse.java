package in.food.swiggyCloneBackend.dto;

import in.food.swiggyCloneBackend.enums.AccountStatus;

import java.time.LocalDateTime;

public record AdminUserResponse(

        Long userId,
        String name,
        String email,
        String phone,
        boolean phoneVerified,
        AccountStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}