package in.food.swiggyCloneBackend.service;

import in.food.swiggyCloneBackend.dto.PageResponse;
import in.food.swiggyCloneBackend.dto.PartnerCreateRequest;
import in.food.swiggyCloneBackend.dto.PartnerUpdateRequest;
import in.food.swiggyCloneBackend.dto.PartnerResponse;

import in.food.swiggyCloneBackend.entity.DeliveryPartner;
import in.food.swiggyCloneBackend.enums.AccountStatus;

import in.food.swiggyCloneBackend.exception.BadRequestException;
import in.food.swiggyCloneBackend.exception.ResourceNotFoundException;

import in.food.swiggyCloneBackend.repository.DeliveryPartnerRepository;
import in.food.swiggyCloneBackend.util.PaginationUtils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AdminPartnerService {

    private final DeliveryPartnerRepository partnerRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminPartnerService(
            DeliveryPartnerRepository partnerRepository,
            PasswordEncoder passwordEncoder) {

        this.partnerRepository = partnerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // GET ALL PARTNERS
    @Transactional(readOnly = true)
    public PageResponse<PartnerResponse> getPartners(
            String search,
            AccountStatus status,
            Integer page,
            Integer size) {

        Pageable pageable =
                PaginationUtils.createPageable(page, size);

        pageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "partnerId")
        );

        String keyword = search == null
                ? ""
                : search.trim();

        Page<DeliveryPartner> partners =
                partnerRepository.searchPartners(
                        status,
                        keyword,
                        pageable
                );

        return PageResponse.from(
                partners.map(this::toResponse)
        );
    }

    // CREATE PARTNER
    @Transactional
    public PartnerResponse createPartner(
            PartnerCreateRequest request) {

        String email = normalizeEmail(request.email());

        String phone = request.phone();

        String vehicleNumber =
                normalizeVehicleNumber(request.vehicleNumber());

        if (partnerRepository.existsByEmail(email)) {

            throw new BadRequestException(
                    "Email already registered"
            );
        }

        if (partnerRepository.existsByPhone(phone)) {

            throw new BadRequestException(
                    "Phone number already registered"
            );
        }

        if (partnerRepository.existsByVehicleNumber(
                vehicleNumber)) {

            throw new BadRequestException(
                    "Vehicle number already registered"
            );
        }

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadRequestException(
                    "Password cannot exceed 72 bytes"
            );
        }

        DeliveryPartner partner = new DeliveryPartner();

        partner.setName(request.name().trim());
        partner.setEmail(email);
        partner.setPhone(phone);
        partner.setVehicleNumber(vehicleNumber);

        partner.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        partner.setStatus(AccountStatus.ACTIVE);
        partner.setAvailable(false);

        return toResponse(
                partnerRepository.save(partner)
        );
    }

    // UPDATE PARTNER
    @Transactional
    public PartnerResponse updatePartner(
            Long partnerId,
            PartnerUpdateRequest request) {

        DeliveryPartner partner = findPartner(partnerId);

        String email = normalizeEmail(request.email());

        String phone = request.phone();

        String vehicleNumber =
                normalizeVehicleNumber(request.vehicleNumber());

        if (partnerRepository.existsByEmailAndPartnerIdNot(
                email, partnerId)) {

            throw new BadRequestException(
                    "Email already registered"
            );
        }

        if (partnerRepository.existsByPhoneAndPartnerIdNot(
                phone, partnerId)) {

            throw new BadRequestException(
                    "Phone number already registered"
            );
        }

        if (partnerRepository
                .existsByVehicleNumberAndPartnerIdNot(
                        vehicleNumber, partnerId)) {

            throw new BadRequestException(
                    "Vehicle number already registered"
            );
        }

        partner.setName(request.name().trim());
        partner.setEmail(email);
        partner.setPhone(phone);
        partner.setVehicleNumber(vehicleNumber);

        return toResponse(
                partnerRepository.save(partner)
        );
    }

    // BLOCK PARTNER
    @Transactional
    public PartnerResponse blockPartner(Long partnerId) {

        DeliveryPartner partner = findPartner(partnerId);

        partner.setStatus(AccountStatus.BLOCKED);
        partner.setAvailable(false);

        return toResponse(
                partnerRepository.save(partner)
        );
    }

    // UNBLOCK PARTNER
    @Transactional
    public PartnerResponse unblockPartner(Long partnerId) {

        DeliveryPartner partner = findPartner(partnerId);

        if (partner.getStatus() == AccountStatus.BLOCKED) {

            partner.setStatus(AccountStatus.ACTIVE);
            partner.setAvailable(false);
        }

        return toResponse(
                partnerRepository.save(partner)
        );
    }

    // FIND PARTNER
    private DeliveryPartner findPartner(Long partnerId) {

        return partnerRepository
                .findById(partnerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Delivery partner not found"
                        )
                );
    }

    // NORMALIZE EMAIL
    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    // NORMALIZE VEHICLE NUMBER
    private String normalizeVehicleNumber(
            String vehicleNumber) {

        return vehicleNumber
                .replaceAll("\\s+", "")
                .toUpperCase(Locale.ROOT);
    }

    // ENTITY TO DTO
    private PartnerResponse toResponse(
            DeliveryPartner partner) {

        return new PartnerResponse(

                partner.getPartnerId(),
                partner.getName(),
                partner.getEmail(),
                partner.getPhone(),
                partner.getVehicleNumber(),
                partner.getStatus(),
                partner.isAvailable(),
                partner.getCreatedAt()
        );
    }
}