package in.food.swiggyCloneBackend.config;

import in.food.swiggyCloneBackend.entity.Admin;
import in.food.swiggyCloneBackend.enums.AccountStatus;
import in.food.swiggyCloneBackend.repository.AdminRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String password = System.getenv(
                "ADMIN_SEED_PASSWORD");

        if (password == null || password.isBlank()) {
            return;
        }

        if (adminRepository
                .findByEmail("admin@swiggy.local")
                .isEmpty()) {

            Admin admin = new Admin();

            admin.setName("Admin");
            admin.setEmail("admin@swiggy.local");

            admin.setPasswordHash(
                    passwordEncoder.encode(password));

            admin.setStatus(AccountStatus.ACTIVE);

            adminRepository.save(admin);
        }
    }
}