package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.Restaurant;
import in.food.swiggyCloneBackend.enums.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RestaurantRepository
        extends JpaRepository<Restaurant, Long> {

    Optional<Restaurant> findByOwner_OwnerId(Long ownerId);

    List<Restaurant> findByApprovalStatus(
            ApprovalStatus approvalStatus);

    List<Restaurant> findByApprovalStatusAndOpenTrue(
            ApprovalStatus approvalStatus);

    boolean existsByFssaiLicense(String fssaiLicense);

    boolean existsByFssaiLicenseAndRestaurantIdNot(
            String fssaiLicense,
            Long restaurantId
    );

    Page<Restaurant> findByApprovalStatus(
            ApprovalStatus approvalStatus,
            Pageable pageable
    );

    Page<Restaurant> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    Page<Restaurant> findByApprovalStatusAndNameContainingIgnoreCase(
            ApprovalStatus approvalStatus,
            String name,
            Pageable pageable
    );
}