package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MenuItemRepository
        extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByRestaurant_RestaurantId(
            Long restaurantId);

    List<MenuItem> findByRestaurant_RestaurantIdAndAvailableTrue(
            Long restaurantId);

    List<MenuItem> findByCategory_CategoryId(
            Long categoryId);
}