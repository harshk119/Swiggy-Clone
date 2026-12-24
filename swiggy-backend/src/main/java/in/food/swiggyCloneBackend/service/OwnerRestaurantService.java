package in.food.swiggyCloneBackend.service;

import in.food.swiggyCloneBackend.dto.RestaurantRequest;
import in.food.swiggyCloneBackend.dto.RestaurantResponse;
import in.food.swiggyCloneBackend.entity.Restaurant;
import in.food.swiggyCloneBackend.entity.RestaurantAddress;
import in.food.swiggyCloneBackend.entity.RestaurantOwner;
import in.food.swiggyCloneBackend.enums.ApprovalStatus;
import in.food.swiggyCloneBackend.exception.BadRequestException;
import in.food.swiggyCloneBackend.exception.ForbiddenException;
import in.food.swiggyCloneBackend.exception.ResourceNotFoundException;
import in.food.swiggyCloneBackend.repository.RestaurantRepository;
import in.food.swiggyCloneBackend.repository.RestaurantOwnerRepository;
import in.food.swiggyCloneBackend.repository.RestaurantAddressRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OwnerRestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantOwnerRepository ownerRepository;
    private final RestaurantAddressRepository addressRepository;

    public OwnerRestaurantService(
            RestaurantRepository restaurantRepository,
            RestaurantOwnerRepository ownerRepository,
            RestaurantAddressRepository addressRepository) {

        this.restaurantRepository = restaurantRepository;
        this.ownerRepository = ownerRepository;
        this.addressRepository = addressRepository;
    }

    // CREATE RESTAURANT
    @Transactional
    public RestaurantResponse createRestaurant(
            Long ownerId,
            RestaurantRequest request) {

        if (restaurantRepository
                .findByOwner_OwnerId(ownerId).isPresent()) {

            throw new BadRequestException(
                    "You already have a restaurant"
            );
        }

        if (restaurantRepository
                .existsByFssaiLicense(request.fssaiLicense())) {

            throw new BadRequestException(
                    "FSSAI license already registered"
            );
        }

        RestaurantOwner owner = ownerRepository
                .findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant owner not found"
                        )
                );

        Restaurant restaurant = new Restaurant();

        restaurant.setOwner(owner);

        updateRestaurantFields(restaurant, request);

        restaurant.setApprovalStatus(ApprovalStatus.PENDING);
        restaurant.setOpen(false);
        restaurant.setRejectionReason(null);

        restaurantRepository.save(restaurant);

        RestaurantAddress address = new RestaurantAddress();

        address.setRestaurant(restaurant);

        updateAddressFields(address, request);

        addressRepository.save(address);

        return toResponse(restaurant, address);
    }

    // GET RESTAURANT
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurant(Long ownerId) {

        Restaurant restaurant = findRestaurant(ownerId);

        RestaurantAddress address = findAddress(
                restaurant.getRestaurantId()
        );

        return toResponse(restaurant, address);
    }

    // UPDATE RESTAURANT
    @Transactional
    public RestaurantResponse updateRestaurant(
            Long ownerId,
            RestaurantRequest request) {

        Restaurant restaurant = findRestaurant(ownerId);

        if (restaurant.getApprovalStatus()
                == ApprovalStatus.BLOCKED) {

            throw new ForbiddenException(
                    "Blocked restaurants cannot be edited"
            );
        }

        if (restaurantRepository
                .existsByFssaiLicenseAndRestaurantIdNot(
                        request.fssaiLicense(),
                        restaurant.getRestaurantId())) {

            throw new BadRequestException(
                    "FSSAI license already registered"
            );
        }

        updateRestaurantFields(restaurant, request);

        if (restaurant.getApprovalStatus()
                == ApprovalStatus.REJECTED) {

            restaurant.setApprovalStatus(ApprovalStatus.PENDING);
            restaurant.setRejectionReason(null);
            restaurant.setOpen(false);
        }

        RestaurantAddress address = findAddress(
                restaurant.getRestaurantId()
        );

        updateAddressFields(address, request);

        restaurantRepository.save(restaurant);
        addressRepository.save(address);

        return toResponse(restaurant, address);
    }

    // OPEN OR CLOSE RESTAURANT
    @Transactional
    public RestaurantResponse updateOpenStatus(
            Long ownerId,
            boolean open) {

        Restaurant restaurant = findRestaurant(ownerId);

        if (restaurant.getApprovalStatus()
                != ApprovalStatus.APPROVED) {

            throw new BadRequestException(
                    "Only approved restaurants can change open status"
            );
        }

        restaurant.setOpen(open);

        restaurantRepository.save(restaurant);

        RestaurantAddress address = findAddress(
                restaurant.getRestaurantId()
        );

        return toResponse(restaurant, address);
    }

    // FIND RESTAURANT BY OWNER
    private Restaurant findRestaurant(Long ownerId) {

        return restaurantRepository
                .findByOwner_OwnerId(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant not found"
                        )
                );
    }

    // FIND RESTAURANT ADDRESS
    private RestaurantAddress findAddress(Long restaurantId) {

        return addressRepository
                .findByRestaurant_RestaurantId(restaurantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant address not found"
                        )
                );
    }

    // UPDATE RESTAURANT FIELDS
    private void updateRestaurantFields(
            Restaurant restaurant,
            RestaurantRequest request) {

        restaurant.setName(request.name().trim());
        restaurant.setDescription(request.description());
        restaurant.setFssaiLicense(request.fssaiLicense());
        restaurant.setAvgPrepTimeMins(request.avgPrepTimeMins());
        restaurant.setCostForTwo(request.costForTwo());
        restaurant.setImageUrl(request.imageUrl());
        restaurant.setCuisine(request.cuisine());
    }

    // UPDATE ADDRESS FIELDS
    private void updateAddressFields(
            RestaurantAddress address,
            RestaurantRequest request) {

        address.setStreet(request.street());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPincode(request.pincode());
        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
    }

    // ENTITY TO DTO
    private RestaurantResponse toResponse(
            Restaurant restaurant,
            RestaurantAddress address) {

        return new RestaurantResponse(

                restaurant.getRestaurantId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getFssaiLicense(),
                restaurant.getAvgPrepTimeMins(),
                restaurant.getCostForTwo(),
                restaurant.getImageUrl(),
                restaurant.getCuisine(),
                restaurant.getApprovalStatus(),
                restaurant.getRejectionReason(),
                Boolean.TRUE.equals(restaurant.getOpen()),

                address.getStreet(),
                address.getCity(),
                address.getState(),
                address.getPincode(),
                address.getLatitude(),
                address.getLongitude()
        );
    }
}