package in.food.swiggyCloneBackend.repository;

import in.food.swiggyCloneBackend.entity.DeliveryPartner;
import in.food.swiggyCloneBackend.enums.AccountStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
            AccountStatus status
    );

    // DUPLICATE CHECKS DURING UPDATE

    boolean existsByEmailAndPartnerIdNot(
            String email,
            Long partnerId
    );

    boolean existsByPhoneAndPartnerIdNot(
            String phone,
            Long partnerId
    );

    boolean existsByVehicleNumberAndPartnerIdNot(
            String vehicleNumber,
            Long partnerId
    );

    // SEARCH, FILTER AND PAGINATION

    @Query("""
            SELECT p FROM DeliveryPartner p
            WHERE (:status IS NULL OR p.status = :status)
            AND (
                LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.email) LIKE LOWER(CONCAT('%', :search, '%'))
                OR p.phone LIKE CONCAT('%', :search, '%')
                OR LOWER(p.vehicleNumber) LIKE
                   LOWER(CONCAT('%', :search, '%'))
            )
            """)
    Page<DeliveryPartner> searchPartners(
            @Param("status") AccountStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}