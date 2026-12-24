package in.food.swiggyCloneBackend.service;

import in.food.swiggyCloneBackend.dto.LoginRequest;
import in.food.swiggyCloneBackend.dto.LoginResponse;
import in.food.swiggyCloneBackend.dto.OwnerRegisterRequest;
import in.food.swiggyCloneBackend.entity.Admin;
import in.food.swiggyCloneBackend.entity.RestaurantOwner;
import in.food.swiggyCloneBackend.enums.AccountStatus;
import in.food.swiggyCloneBackend.enums.Role;
import in.food.swiggyCloneBackend.exception.BadRequestException;
import in.food.swiggyCloneBackend.repository.AdminRepository;
import in.food.swiggyCloneBackend.repository.RestaurantOwnerRepository;
import in.food.swiggyCloneBackend.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final AdminRepository adminRepository;
    private final RestaurantOwnerRepository ownerRepository ;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthService(AdminRepository adminRepository,RestaurantOwnerRepository ownerRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.adminRepository = adminRepository;
        this.ownerRepository= ownerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    public LoginResponse staffLogin(LoginRequest request)
    {
        return switch (request.role()){
            case ADMIN -> adminLogin(request);

            case OWNER -> ownerLogin(request);

            case PARTNER,CUSTOMER -> throw new BadCredentialsException("Invalid Credentials");
        };
    }

    private LoginResponse adminLogin(LoginRequest request){
        Admin admin=adminRepository.findByEmail(request.email())
                .orElseThrow(()->new BadCredentialsException("Invalid Credentials"));
        if(admin.getStatus() != AccountStatus.ACTIVE){
            throw new BadCredentialsException("Invalid Credentials");
        }
        if(!passwordEncoder.matches(request.password(),admin.getPasswordHash())){
            throw new BadCredentialsException("Invalid Credentials");
        }
        String token=jwtService.generateToken(admin.getId(), Role.ADMIN);
        return new LoginResponse(token,Role.ADMIN,admin.getName());
    }

    private LoginResponse ownerLogin(LoginRequest request) {

        RestaurantOwner owner = ownerRepository
                .findByEmail(request.email())
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid credentials"
                        )
                );

        if (owner.getStatus() != AccountStatus.ACTIVE
                || !passwordEncoder.matches(
                request.password(),
                owner.getPasswordHash())) {

            throw new BadCredentialsException(
                    "Invalid credentials"
            );
        }

        String token = jwtService.generateToken(
                owner.getOwnerId(),
                Role.OWNER
        );

        return new LoginResponse(
                token,
                Role.OWNER,
                owner.getName()
        );
    }

    @Transactional
    public LoginResponse ownerRegister(OwnerRegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String phone = request.phone();

        // Check duplicate email
        if (ownerRepository.existsByEmail(email)) {
            throw new BadRequestException(
                    "Email already registered"
            );
        }

        // Check duplicate phone
        if (ownerRepository.existsByPhone(phone)) {
            throw new BadRequestException(
                    "Phone number already registered"
            );
        }

        // Create owner
        RestaurantOwner owner = new RestaurantOwner();

        owner.setName(request.name().trim());
        owner.setEmail(email);
        owner.setPhone(phone);

        owner.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        owner.setStatus(AccountStatus.ACTIVE);

        // Save owner
        RestaurantOwner savedOwner = ownerRepository.save(owner);

        // Generate JWT
        String token = jwtService.generateToken(
                savedOwner.getOwnerId(),
                Role.OWNER
        );

        // Return login response
        return new LoginResponse(
                token,
                Role.OWNER,
                savedOwner.getName()
        );
    }
}
