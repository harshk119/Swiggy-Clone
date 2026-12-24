package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.Restaurant;
import in.food.swiggyCloneBackend.enums.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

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
}