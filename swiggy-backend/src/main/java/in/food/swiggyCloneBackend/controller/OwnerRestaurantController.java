package in.food.swiggyCloneBackend.controller;

import in.food.swiggyCloneBackend.dto.RestaurantRequest;
import in.food.swiggyCloneBackend.dto.RestaurantResponse;
import in.food.swiggyCloneBackend.dto.RestaurantOpenRequest;
import in.food.swiggyCloneBackend.service.OwnerRestaurantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/owner/restaurant")
public class OwnerRestaurantController {

    private final OwnerRestaurantService restaurantService;

    public OwnerRestaurantController(
            OwnerRestaurantService restaurantService) {

        this.restaurantService = restaurantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantResponse createRestaurant(
            @AuthenticationPrincipal Long ownerId,
            @Valid @RequestBody RestaurantRequest request) {

        return restaurantService.createRestaurant(
                ownerId, request
        );
    }

    @GetMapping
    public RestaurantResponse getRestaurant(
            @AuthenticationPrincipal Long ownerId) {

        return restaurantService.getRestaurant(ownerId);
    }

    @PutMapping
    public RestaurantResponse updateRestaurant(
            @AuthenticationPrincipal Long ownerId,
            @Valid @RequestBody RestaurantRequest request) {

        return restaurantService.updateRestaurant(
                ownerId, request
        );
    }

    @PatchMapping("/open")
    public RestaurantResponse updateOpenStatus(
            @AuthenticationPrincipal Long ownerId,
            @Valid @RequestBody RestaurantOpenRequest request) {

        return restaurantService.updateOpenStatus(
                ownerId, request.open()
        );
    }
}