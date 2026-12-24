package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.DeliveryPartner;
import in.food.swiggyCloneBackend.enums.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DeliveryPartnerRepository
        extends JpaRepository<DeliveryPartner, Long> {

    Optional<DeliveryPartner> findByEmail(String email);

    Optional<DeliveryPartner> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByVehicleNumber(String vehicleNumber);

    List<DeliveryPartner> findByStatusAndAvailableTrue(
            AccountStatus status);
}