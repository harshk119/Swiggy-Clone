package in.food.swiggyCloneBackend.security;

import in.food.swiggyCloneBackend.enums.AccountStatus;
import in.food.swiggyCloneBackend.enums.Role;
import in.food.swiggyCloneBackend.repository.AdminRepository;

import in.food.swiggyCloneBackend.repository.RestaurantOwnerRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AdminRepository adminRepository;
    private final RestaurantOwnerRepository ownerRepository;

    public JwtAuthFilter(
            JwtService jwtService,
            AdminRepository adminRepository,
            RestaurantOwnerRepository ownerRepository) {

        this.jwtService = jwtService;
        this.adminRepository = adminRepository;
        this.ownerRepository = ownerRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null ||
                !header.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        if (jwtService.validateToken(token)) {

            Long userId = jwtService.extractUserId(token);
            Role role = jwtService.extractRole(token);

            if (isAccountActive(userId, role)) {

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_" + role.name())
                                )
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(auth);
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAccountActive(Long userId, Role role) {

        return switch (role) {

            case ADMIN -> adminRepository
                    .findById(userId)
                    .map(admin -> admin.getStatus()
                            == AccountStatus.ACTIVE)
                    .orElse(false);

            case OWNER -> ownerRepository
                    .findById(userId)
                    .map(owner ->
                            owner.getStatus() == AccountStatus.ACTIVE)
                    .orElse(false);

            case  PARTNER, CUSTOMER -> false;
        };
    }
}