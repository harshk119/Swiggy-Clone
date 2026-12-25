package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.RestaurantOwner;
import in.food.swiggyCloneBackend.enums.AccountStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RestaurantOwnerRepository
        extends JpaRepository<RestaurantOwner, Long> {

    Optional<RestaurantOwner> findByEmail(String email);

    Optional<RestaurantOwner> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    // SEARCH, FILTER AND PAGINATION

    @Query("""
            SELECT o FROM RestaurantOwner o
            WHERE (:status IS NULL OR o.status = :status)
            AND (
                LOWER(o.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(o.email) LIKE LOWER(CONCAT('%', :search, '%'))
                OR o.phone LIKE CONCAT('%', :search, '%')
            )
            """)
    Page<RestaurantOwner> searchOwners(
            @Param("status") AccountStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}