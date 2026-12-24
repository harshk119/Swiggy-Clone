package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.RestaurantOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RestaurantOwnerRepository
        extends JpaRepository<RestaurantOwner, Long> {

    Optional<RestaurantOwner> findByEmail(String email);

    Optional<RestaurantOwner> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);
}