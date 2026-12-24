package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    Optional<Category> findByCategoryName(String categoryName);

    List<Category> findByActiveTrue();

    boolean existsByCategoryName(String categoryName);
}