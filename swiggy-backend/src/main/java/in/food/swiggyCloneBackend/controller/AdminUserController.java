package in.food.swiggyCloneBackend.controller;

import in.food.swiggyCloneBackend.dto.AdminUserResponse;
import in.food.swiggyCloneBackend.dto.PageResponse;

import in.food.swiggyCloneBackend.enums.AccountStatus;
import in.food.swiggyCloneBackend.service.AdminUserService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService userService;

    public AdminUserController(
            AdminUserService userService) {

        this.userService = userService;
    }

    // GET ALL USERS
    @GetMapping
    public PageResponse<AdminUserResponse> getUsers(

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            AccountStatus status,

            @RequestParam(required = false)
            Integer page,

            @RequestParam(required = false)
            Integer size) {

        return userService.getUsers(
                search,
                status,
                page,
                size
        );
    }

    // BLOCK USER
    @PatchMapping("/{id}/block")
    public AdminUserResponse blockUser(
            @PathVariable("id") Long userId) {

        return userService.blockUser(userId);
    }

    // UNBLOCK USER
    @PatchMapping("/{id}/unblock")
    public AdminUserResponse unblockUser(
            @PathVariable("id") Long userId) {

        return userService.unblockUser(userId);
    }
}