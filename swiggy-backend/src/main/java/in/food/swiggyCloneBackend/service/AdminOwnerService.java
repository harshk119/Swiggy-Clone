package in.food.swiggyCloneBackend.service;

import in.food.swiggyCloneBackend.dto.AdminOwnerResponse;
import in.food.swiggyCloneBackend.dto.PageResponse;

import in.food.swiggyCloneBackend.entity.Restaurant;
import in.food.swiggyCloneBackend.entity.RestaurantOwner;

import in.food.swiggyCloneBackend.enums.AccountStatus;

import in.food.swiggyCloneBackend.exception.ResourceNotFoundException;

import in.food.swiggyCloneBackend.repository.RestaurantOwnerRepository;
import in.food.swiggyCloneBackend.repository.RestaurantRepository;

import in.food.swiggyCloneBackend.util.PaginationUtils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminOwnerService {

    private final RestaurantOwnerRepository ownerRepository;
    private final RestaurantRepository restaurantRepository;

    public AdminOwnerService(
            RestaurantOwnerRepository ownerRepository,
            RestaurantRepository restaurantRepository) {

        this.ownerRepository = ownerRepository;
        this.restaurantRepository = restaurantRepository;
    }

    // GET ALL OWNERS
    @Transactional(readOnly = true)
    public PageResponse<AdminOwnerResponse> getOwners(
            String search,
            AccountStatus status,
            Integer page,
            Integer size) {

        Pageable pageable =
                PaginationUtils.createPageable(page, size);

        pageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "ownerId")
        );

        String keyword = search == null
                ? ""
                : search.trim();

        Page<RestaurantOwner> owners =
                ownerRepository.searchOwners(
                        status,
                        keyword,
                        pageable
                );

        return PageResponse.from(
                owners.map(this::toResponse)
        );
    }

    // BLOCK OWNER
    @Transactional
    public AdminOwnerResponse blockOwner(Long ownerId) {

        RestaurantOwner owner = findOwner(ownerId);

        owner.setStatus(AccountStatus.BLOCKED);

        ownerRepository.save(owner);

        // Close the owner's restaurant if it exists
        restaurantRepository
                .findByOwner_OwnerId(ownerId)
                .ifPresent(restaurant -> {

                    restaurant.setOpen(false);

                    restaurantRepository.save(restaurant);
                });

        return toResponse(owner);
    }

    // UNBLOCK OWNER
    @Transactional
    public AdminOwnerResponse unblockOwner(Long ownerId) {

        RestaurantOwner owner = findOwner(ownerId);

        owner.setStatus(AccountStatus.ACTIVE);

        return toResponse(
                ownerRepository.save(owner)
        );
    }

    // FIND OWNER
    private RestaurantOwner findOwner(Long ownerId) {

        return ownerRepository
                .findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant owner not found"
                        )
                );
    }

    // ENTITY TO DTO
    private AdminOwnerResponse toResponse(
            RestaurantOwner owner) {

        Restaurant restaurant = restaurantRepository
                .findByOwner_OwnerId(owner.getOwnerId())
                .orElse(null);

        return new AdminOwnerResponse(

                owner.getOwnerId(),
                owner.getName(),
                owner.getEmail(),
                owner.getPhone(),
                owner.getStatus(),

                restaurant == null
                        ? null
                        : restaurant.getRestaurantId(),

                restaurant == null
                        ? null
                        : restaurant.getName(),

                restaurant == null
                        ? null
                        : restaurant.getApprovalStatus(),

                owner.getCreatedAt()
        );
    }
}