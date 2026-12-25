package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.User;
import in.food.swiggyCloneBackend.enums.AccountStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByPhone(String phone);

    Optional<User> findByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);

    // SEARCH, FILTER AND PAGINATION

    @Query("""
            SELECT u FROM User u
            WHERE (:status IS NULL OR u.status = :status)
            AND (
                LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
                OR u.phone LIKE CONCAT('%', :search, '%')
            )
            """)
    Page<User> searchUsers(
            @Param("status") AccountStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}