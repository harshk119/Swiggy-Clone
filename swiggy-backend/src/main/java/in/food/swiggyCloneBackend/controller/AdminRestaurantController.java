package in.food.swiggyCloneBackend.controller;

import in.food.swiggyCloneBackend.dto.AdminRestaurantResponse;
import in.food.swiggyCloneBackend.dto.PageResponse;
import in.food.swiggyCloneBackend.dto.RestaurantRejectRequest;

import in.food.swiggyCloneBackend.enums.ApprovalStatus;

import in.food.swiggyCloneBackend.service.AdminRestaurantService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/restaurants")
public class AdminRestaurantController {

    private final AdminRestaurantService restaurantService;

    public AdminRestaurantController(
            AdminRestaurantService restaurantService) {

        this.restaurantService = restaurantService;
    }

    // GET ALL RESTAURANTS
    @GetMapping
    public PageResponse<AdminRestaurantResponse> getRestaurants(

            @RequestParam(required = false)
            ApprovalStatus status,

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            Integer page,

            @RequestParam(required = false)
            Integer size) {

        return restaurantService.getRestaurants(
                status,
                search,
                page,
                size
        );
    }

    // APPROVE RESTAURANT
    @PatchMapping("/{id}/approve")
    public AdminRestaurantResponse approve(
            @PathVariable("id") Long restaurantId) {

        return restaurantService.approve(restaurantId);
    }

    // REJECT RESTAURANT
    @PatchMapping("/{id}/reject")
    public AdminRestaurantResponse reject(
            @PathVariable("id") Long restaurantId,
            @Valid @RequestBody RestaurantRejectRequest request) {

        return restaurantService.reject(
                restaurantId,
                request.reason()
        );
    }

    // BLOCK RESTAURANT
    @PatchMapping("/{id}/block")
    public AdminRestaurantResponse block(
            @PathVariable("id") Long restaurantId) {

        return restaurantService.block(restaurantId);
    }

    // UNBLOCK RESTAURANT
    @PatchMapping("/{id}/unblock")
    public AdminRestaurantResponse unblock(
            @PathVariable("id") Long restaurantId) {

        return restaurantService.unblock(restaurantId);
    }
}