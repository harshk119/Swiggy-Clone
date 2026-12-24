package in.food.swiggyCloneBackend.controller;

import in.food.swiggyCloneBackend.dto.MenuItemRequest;
import in.food.swiggyCloneBackend.dto.MenuItemResponse;
import in.food.swiggyCloneBackend.dto.MenuAvailabilityRequest;
import in.food.swiggyCloneBackend.dto.CategoryResponse;

import in.food.swiggyCloneBackend.service.MenuService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/owner")
public class OwnerMenuController {

    private final MenuService menuService;

    public OwnerMenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    // GET ALL MENU ITEMS
    @GetMapping("/menu")
    public List<MenuItemResponse> getMenu(
            @AuthenticationPrincipal Long ownerId) {

        Long restaurantId =
                menuService.getRestaurantIdForOwner(ownerId);

        return menuService.getAll(restaurantId);
    }

    // CREATE MENU ITEM
    @PostMapping("/menu")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemResponse createMenuItem(
            @AuthenticationPrincipal Long ownerId,
            @Valid @RequestBody MenuItemRequest request) {

        Long restaurantId =
                menuService.getRestaurantIdForOwner(ownerId);

        return menuService.create(
                restaurantId, request
        );
    }

    // UPDATE MENU ITEM
    @PutMapping("/menu/{id}")
    public MenuItemResponse updateMenuItem(
            @AuthenticationPrincipal Long ownerId,
            @PathVariable("id") Long menuItemId,
            @Valid @RequestBody MenuItemRequest request) {

        Long restaurantId =
                menuService.getRestaurantIdForOwner(ownerId);

        return menuService.update(
                restaurantId, menuItemId, request
        );
    }

    // UPDATE AVAILABILITY
    @PatchMapping("/menu/{id}/availability")
    public MenuItemResponse updateAvailability(
            @AuthenticationPrincipal Long ownerId,
            @PathVariable("id") Long menuItemId,
            @Valid @RequestBody MenuAvailabilityRequest request) {

        Long restaurantId =
                menuService.getRestaurantIdForOwner(ownerId);

        return menuService.updateAvailability(
                restaurantId,
                menuItemId,
                request.available()
        );
    }

    // GET ACTIVE CATEGORIES
    @GetMapping("/categories")
    public List<CategoryResponse> getCategories() {

        return menuService.getActiveCategories();
    }
}