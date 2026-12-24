package in.food.swiggyCloneBackend.service;

import in.food.swiggyCloneBackend.dto.AdminRestaurantResponse;
import in.food.swiggyCloneBackend.dto.PageResponse;

import in.food.swiggyCloneBackend.entity.Restaurant;
import in.food.swiggyCloneBackend.entity.RestaurantAddress;

import in.food.swiggyCloneBackend.enums.ApprovalStatus;

import in.food.swiggyCloneBackend.exception.BadRequestException;
import in.food.swiggyCloneBackend.exception.ResourceNotFoundException;

import in.food.swiggyCloneBackend.repository.RestaurantRepository;
import in.food.swiggyCloneBackend.repository.RestaurantAddressRepository;

import in.food.swiggyCloneBackend.util.PaginationUtils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminRestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantAddressRepository addressRepository;

    public AdminRestaurantService(
            RestaurantRepository restaurantRepository,
            RestaurantAddressRepository addressRepository) {

        this.restaurantRepository = restaurantRepository;
        this.addressRepository = addressRepository;
    }

    // GET ALL RESTAURANTS WITH FILTERS
    @Transactional(readOnly = true)
    public PageResponse<AdminRestaurantResponse> getRestaurants(
            ApprovalStatus status,
            String search,
            Integer page,
            Integer size) {

        Pageable pageable =
                PaginationUtils.createPageable(page, size);

        pageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "restaurantId")
        );

        String keyword = search == null
                ? ""
                : search.trim();

        Page<Restaurant> restaurants;

        if (status != null && !keyword.isEmpty()) {

            restaurants = restaurantRepository
                    .findByApprovalStatusAndNameContainingIgnoreCase(
                            status,
                            keyword,
                            pageable
                    );

        } else if (status != null) {

            restaurants = restaurantRepository
                    .findByApprovalStatus(status, pageable);

        } else if (!keyword.isEmpty()) {

            restaurants = restaurantRepository
                    .findByNameContainingIgnoreCase(
                            keyword,
                            pageable
                    );

        } else {

            restaurants = restaurantRepository.findAll(pageable);
        }

        return PageResponse.from(
                restaurants.map(this::toResponse)
        );
    }

    // APPROVE RESTAURANT
    @Transactional
    public AdminRestaurantResponse approve(Long restaurantId) {

        Restaurant restaurant = findRestaurant(restaurantId);

        if (restaurant.getApprovalStatus()
                != ApprovalStatus.PENDING) {

            throw new BadRequestException(
                    "Only pending restaurants can be approved"
            );
        }

        restaurant.setApprovalStatus(ApprovalStatus.APPROVED);
        restaurant.setRejectionReason(null);
        restaurant.setOpen(false);

        return toResponse(
                restaurantRepository.save(restaurant)
        );
    }

    // REJECT RESTAURANT
    @Transactional
    public AdminRestaurantResponse reject(
            Long restaurantId,
            String reason) {

        Restaurant restaurant = findRestaurant(restaurantId);

        if (restaurant.getApprovalStatus()
                != ApprovalStatus.PENDING) {

            throw new BadRequestException(
                    "Only pending restaurants can be rejected"
            );
        }

        restaurant.setApprovalStatus(ApprovalStatus.REJECTED);
        restaurant.setRejectionReason(reason.trim());
        restaurant.setOpen(false);

        return toResponse(
                restaurantRepository.save(restaurant)
        );
    }

    // BLOCK RESTAURANT
    @Transactional
    public AdminRestaurantResponse block(Long restaurantId) {

        Restaurant restaurant = findRestaurant(restaurantId);

        if (restaurant.getApprovalStatus()
                != ApprovalStatus.APPROVED) {

            throw new BadRequestException(
                    "Only approved restaurants can be blocked"
            );
        }

        restaurant.setApprovalStatus(ApprovalStatus.BLOCKED);
        restaurant.setOpen(false);

        return toResponse(
                restaurantRepository.save(restaurant)
        );
    }

    // UNBLOCK RESTAURANT
    @Transactional
    public AdminRestaurantResponse unblock(Long restaurantId) {

        Restaurant restaurant = findRestaurant(restaurantId);

        if (restaurant.getApprovalStatus()
                != ApprovalStatus.BLOCKED) {

            throw new BadRequestException(
                    "Only blocked restaurants can be unblocked"
            );
        }

        restaurant.setApprovalStatus(ApprovalStatus.APPROVED);
        restaurant.setRejectionReason(null);
        restaurant.setOpen(false);

        return toResponse(
                restaurantRepository.save(restaurant)
        );
    }

    // FIND RESTAURANT BY ID
    private Restaurant findRestaurant(Long restaurantId) {

        return restaurantRepository
                .findById(restaurantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant not found"
                        )
                );
    }

    // ENTITY TO DTO
    private AdminRestaurantResponse toResponse(
            Restaurant restaurant) {

        String city = addressRepository
                .findByRestaurant_RestaurantId(
                        restaurant.getRestaurantId()
                )
                .map(RestaurantAddress::getCity)
                .orElse(null);

        return new AdminRestaurantResponse(

                restaurant.getRestaurantId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getFssaiLicense(),
                restaurant.getCuisine(),
                restaurant.getAvgPrepTimeMins(),
                restaurant.getCostForTwo(),
                restaurant.getImageUrl(),

                restaurant.getOwner().getOwnerId(),
                restaurant.getOwner().getName(),

                city,

                restaurant.getApprovalStatus(),
                restaurant.getRejectionReason(),
                Boolean.TRUE.equals(restaurant.getOpen()),

                restaurant.getCreatedAt()
        );
    }
}