package in.food.swiggyCloneBackend.dto;

import in.food.swiggyCloneBackend.enums.Role;

public record LoginResponse(String token, Role role, String name) {
}
