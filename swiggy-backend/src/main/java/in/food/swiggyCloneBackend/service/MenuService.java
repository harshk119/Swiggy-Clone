package in.food.swiggyCloneBackend.service;

import in.food.swiggyCloneBackend.dto.MenuItemRequest;
import in.food.swiggyCloneBackend.dto.MenuItemResponse;
import in.food.swiggyCloneBackend.dto.CategoryResponse;

import in.food.swiggyCloneBackend.entity.Category;
import in.food.swiggyCloneBackend.entity.MenuItem;
import in.food.swiggyCloneBackend.entity.Restaurant;

import in.food.swiggyCloneBackend.enums.ApprovalStatus;

import in.food.swiggyCloneBackend.exception.BadRequestException;
import in.food.swiggyCloneBackend.exception.ForbiddenException;
import in.food.swiggyCloneBackend.exception.ResourceNotFoundException;

import in.food.swiggyCloneBackend.repository.CategoryRepository;
import in.food.swiggyCloneBackend.repository.MenuItemRepository;
import in.food.swiggyCloneBackend.repository.RestaurantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;

    public MenuService(
            MenuItemRepository menuItemRepository,
            RestaurantRepository restaurantRepository,
            CategoryRepository categoryRepository) {

        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
        this.categoryRepository = categoryRepository;
    }

    // FIND RESTAURANT ID USING OWNER ID
    @Transactional(readOnly = true)
    public Long getRestaurantIdForOwner(Long ownerId) {

        return restaurantRepository
                .findByOwner_OwnerId(ownerId)
                .map(Restaurant::getRestaurantId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Create your restaurant first"
                        )
                );
    }

    // GET ALL MENU ITEMS
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAll(Long restaurantId) {

        return menuItemRepository
                .findByRestaurant_RestaurantId(restaurantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // CREATE MENU ITEM
    @Transactional
    public MenuItemResponse create(
            Long restaurantId,
            MenuItemRequest request) {

        Restaurant restaurant = findRestaurant(restaurantId);

        ensureRestaurantNotBlocked(restaurant);

        Category category = findActiveCategory(
                request.categoryId()
        );

        MenuItem item = new MenuItem();

        item.setRestaurant(restaurant);

        updateMenuItemFields(item, category, request);

        item.setAvailable(true);

        MenuItem savedItem = menuItemRepository.save(item);

        return toResponse(savedItem);
    }

    // UPDATE MENU ITEM
    @Transactional
    public MenuItemResponse update(
            Long restaurantId,
            Long menuItemId,
            MenuItemRequest request) {

        MenuItem item = findMenuItem(
                restaurantId, menuItemId
        );

        ensureRestaurantNotBlocked(item.getRestaurant());

        Category category = findActiveCategory(
                request.categoryId()
        );

        updateMenuItemFields(item, category, request);

        MenuItem savedItem = menuItemRepository.save(item);

        return toResponse(savedItem);
    }

    // UPDATE AVAILABILITY
    @Transactional
    public MenuItemResponse updateAvailability(
            Long restaurantId,
            Long menuItemId,
            boolean available) {

        MenuItem item = findMenuItem(
                restaurantId, menuItemId
        );

        ensureRestaurantNotBlocked(item.getRestaurant());

        item.setAvailable(available);

        MenuItem savedItem = menuItemRepository.save(item);

        return toResponse(savedItem);
    }

    // GET ACTIVE CATEGORIES
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {

        return categoryRepository
                .findByActiveTrue()
                .stream()
                .map(category -> new CategoryResponse(
                        category.getCategoryId(),
                        category.getCategoryName(),
                        category.getDescription()
                ))
                .toList();
    }

    // FIND RESTAURANT
    private Restaurant findRestaurant(Long restaurantId) {

        return restaurantRepository
                .findById(restaurantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant not found"
                        )
                );
    }

    // FIND MENU ITEM WITH RESTAURANT OWNERSHIP CHECK
    private MenuItem findMenuItem(
            Long restaurantId,
            Long menuItemId) {

        return menuItemRepository
                .findByMenuItemIdAndRestaurant_RestaurantId(
                        menuItemId,
                        restaurantId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Menu item not found"
                        )
                );
    }

    // FIND ACTIVE CATEGORY
    private Category findActiveCategory(Long categoryId) {

        Category category = categoryRepository
                .findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found"
                        )
                );

        if (!category.isActive()) {

            throw new BadRequestException(
                    "Category is not active"
            );
        }

        return category;
    }

    // PREVENT BLOCKED RESTAURANT MODIFICATIONS
    private void ensureRestaurantNotBlocked(
            Restaurant restaurant) {

        if (restaurant.getApprovalStatus()
                == ApprovalStatus.BLOCKED) {

            throw new ForbiddenException(
                    "Blocked restaurant cannot modify its menu"
            );
        }
    }

    // UPDATE MENU ITEM FIELDS
    private void updateMenuItemFields(
            MenuItem item,
            Category category,
            MenuItemRequest request) {

        item.setCategory(category);
        item.setName(request.name().trim());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setImageUrl(request.imageUrl());
        item.setVegetarian(request.vegetarian());
    }

    // ENTITY TO DTO
    private MenuItemResponse toResponse(MenuItem item) {

        return new MenuItemResponse(

                item.getMenuItemId(),
                item.getRestaurant().getRestaurantId(),
                item.getCategory().getCategoryId(),
                item.getCategory().getCategoryName(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getImageUrl(),
                item.isVegetarian(),
                item.isAvailable()
        );
    }
}