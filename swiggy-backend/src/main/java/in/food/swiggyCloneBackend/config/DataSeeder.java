package in.food.swiggyCloneBackend.config;

import in.food.swiggyCloneBackend.entity.*;
import in.food.swiggyCloneBackend.enums.AccountStatus;
import in.food.swiggyCloneBackend.enums.ApprovalStatus;
import in.food.swiggyCloneBackend.repository.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final RestaurantOwnerRepository ownerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantAddressRepository restaurantAddressRepository;
    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final DeliveryPartnerRepository partnerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            AdminRepository adminRepository,
            RestaurantOwnerRepository ownerRepository,
            RestaurantRepository restaurantRepository,
            RestaurantAddressRepository restaurantAddressRepository,
            CategoryRepository categoryRepository,
            MenuItemRepository menuItemRepository,
            DeliveryPartnerRepository partnerRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.ownerRepository = ownerRepository;
        this.restaurantRepository = restaurantRepository;
        this.restaurantAddressRepository = restaurantAddressRepository;
        this.categoryRepository = categoryRepository;
        this.menuItemRepository = menuItemRepository;
        this.partnerRepository = partnerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        seedAdmin();

        if (restaurantRepository.count() > 0) {
            System.out.println("Restaurant data already exists. Skipping sample data.");
            return;
        }

        String ownerPassword = getPassword("OWNER_SEED_PASSWORD");
        String partnerPassword = getPassword("PARTNER_SEED_PASSWORD");

        // Categories
        Category pizza = createCategory("Pizza");
        Category burger = createCategory("Burger");
        Category chinese = createCategory("Chinese");
        Category punjabi = createCategory("Punjabi");
        Category southIndian = createCategory("South Indian");
        Category dessert = createCategory("Desserts");

        // Restaurant owners
        RestaurantOwner owner1 = createOwner(
                "Rahul", "owner1@swiggy.local",
                "9000000001", ownerPassword);

        RestaurantOwner owner2 = createOwner(
                "Amit", "owner2@swiggy.local",
                "9000000002", ownerPassword);

        RestaurantOwner owner3 = createOwner(
                "Rohan", "owner3@swiggy.local",
                "9000000003", ownerPassword);

        RestaurantOwner owner4 = createOwner(
                "Karan", "owner4@swiggy.local",
                "9000000004", ownerPassword);

        // Restaurants
        Restaurant r1 = createRestaurant(
                owner1, "Pizza House",
                "10000000000001", "Italian",
                25, "500", ApprovalStatus.APPROVED);

        Restaurant r2 = createRestaurant(
                owner2, "Burger Hub",
                "10000000000002", "Fast Food",
                20, "400", ApprovalStatus.APPROVED);

        Restaurant r3 = createRestaurant(
                owner3, "Punjabi Kitchen",
                "10000000000003", "Punjabi",
                30, "600", ApprovalStatus.PENDING);

        Restaurant r4 = createRestaurant(
                owner4, "South Indian Cafe",
                "10000000000004", "South Indian",
                20, "300", ApprovalStatus.PENDING);

        // Restaurant addresses
        createRestaurantAddress(r1, "Navrangpura", "380009");
        createRestaurantAddress(r2, "Bodakdev", "380054");
        createRestaurantAddress(r3, "Satellite", "380015");
        createRestaurantAddress(r4, "Vastrapur", "380015");

        // Pizza House menu
        createMenuItem(r1, pizza, "Margherita Pizza", "199", true);
        createMenuItem(r1, pizza, "Farmhouse Pizza", "299", true);
        createMenuItem(r1, pizza, "Paneer Pizza", "349", true);
        createMenuItem(r1, dessert, "Chocolate Brownie", "99", true);

        // Burger Hub menu
        createMenuItem(r2, burger, "Veg Burger", "99", true);
        createMenuItem(r2, burger, "Cheese Burger", "149", true);
        createMenuItem(r2, burger, "Chicken Burger", "199", false);
        createMenuItem(r2, dessert, "Chocolate Sundae", "89", true);

        // Delivery partners
        createPartner(
                "Vijay", "partner1@swiggy.local",
                "9000000005", "GJ00AA0001", partnerPassword);

        createPartner(
                "Ajay", "partner2@swiggy.local",
                "9000000006", "GJ00AA0002", partnerPassword);

        // Customers
        createUser("Raj", "user1@swiggy.local", "9000000007");
        createUser("Yash", "user2@swiggy.local", "9000000008");
        createUser("Meet", "user3@swiggy.local", "9000000009");

        System.out.println("Sample data inserted successfully!");
    }

    private void seedAdmin() {

        if (adminRepository.count() > 0) {
            return;
        }

        Admin admin = new Admin();

        admin.setName("Admin");
        admin.setEmail("admin@swiggy.local");
        admin.setPasswordHash(
                passwordEncoder.encode(
                        getPassword("ADMIN_SEED_PASSWORD")
                )
        );
        admin.setStatus(AccountStatus.ACTIVE);

        adminRepository.save(admin);
    }

    private Category createCategory(String name) {

        Category category = new Category();

        category.setCategoryName(name);
        category.setActive(true);

        return categoryRepository.save(category);
    }

    private RestaurantOwner createOwner(
            String name,
            String email,
            String phone,
            String password) {

        RestaurantOwner owner = new RestaurantOwner();

        owner.setName(name);
        owner.setEmail(email);
        owner.setPhone(phone);
        owner.setPasswordHash(passwordEncoder.encode(password));
        owner.setStatus(AccountStatus.ACTIVE);

        return ownerRepository.save(owner);
    }

    private Restaurant createRestaurant(
            RestaurantOwner owner,
            String name,
            String fssaiLicense,
            String cuisine,
            int prepTime,
            String costForTwo,
            ApprovalStatus approvalStatus) {

        Restaurant restaurant = new Restaurant();

        restaurant.setOwner(owner);
        restaurant.setName(name);
        restaurant.setFssaiLicense(fssaiLicense);
        restaurant.setCuisine(cuisine);
        restaurant.setAvgPrepTimeMins(prepTime);
        restaurant.setCostForTwo(new BigDecimal(costForTwo));
        restaurant.setApprovalStatus(approvalStatus);

        restaurant.setOpen(
                approvalStatus == ApprovalStatus.APPROVED
        );

        return restaurantRepository.save(restaurant);
    }

    private void createRestaurantAddress(
            Restaurant restaurant,
            String street,
            String pincode) {

        RestaurantAddress address = new RestaurantAddress();

        address.setRestaurant(restaurant);
        address.setStreet(street);
        address.setCity("Ahmedabad");
        address.setState("Gujarat");
        address.setPincode(pincode);

        restaurantAddressRepository.save(address);
    }

    private void createMenuItem(
            Restaurant restaurant,
            Category category,
            String name,
            String price,
            boolean vegetarian) {

        MenuItem item = new MenuItem();

        item.setRestaurant(restaurant);
        item.setCategory(category);
        item.setName(name);
        item.setPrice(new BigDecimal(price));
        item.setVegetarian(vegetarian);
        item.setAvailable(true);

        menuItemRepository.save(item);
    }

    private void createPartner(
            String name,
            String email,
            String phone,
            String vehicleNumber,
            String password) {

        DeliveryPartner partner = new DeliveryPartner();

        partner.setName(name);
        partner.setEmail(email);
        partner.setPhone(phone);
        partner.setVehicleNumber(vehicleNumber);
        partner.setPasswordHash(passwordEncoder.encode(password));
        partner.setAvailable(true);
        partner.setStatus(AccountStatus.ACTIVE);

        partnerRepository.save(partner);
    }

    private void createUser(
            String name,
            String email,
            String phone) {

        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPhoneVerified(true);
        user.setStatus(AccountStatus.ACTIVE);

        userRepository.save(user);
    }

    private String getPassword(String variableName) {

        String password = System.getenv(variableName);

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    variableName + " is not configured"
            );
        }

        return password;
    }
}