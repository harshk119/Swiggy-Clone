package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin,Long> {
 Optional<Admin> findByEmail(String email);
}
