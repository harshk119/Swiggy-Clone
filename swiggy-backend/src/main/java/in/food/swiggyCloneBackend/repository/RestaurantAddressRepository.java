package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.RestaurantAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RestaurantAddressRepository
        extends JpaRepository<RestaurantAddress, Long> {

    Optional<RestaurantAddress>
    findByRestaurant_RestaurantId(Long restaurantId);
}