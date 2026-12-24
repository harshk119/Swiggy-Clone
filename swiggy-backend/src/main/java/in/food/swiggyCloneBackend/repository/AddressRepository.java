package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AddressRepository
        extends JpaRepository<Address, Long> {

    List<Address> findByUser_UserId(Long userId);

    List<Address> findByUser_UserIdAndActiveTrue(Long userId);

    Optional<Address> findByAddressIdAndUser_UserId(
            Long addressId, Long userId);
}