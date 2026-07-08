package edu.prljic.puzzlestore.initializers;

import edu.prljic.puzzlestore.entities.Manufacturer;
import edu.prljic.puzzlestore.entities.Product;
import edu.prljic.puzzlestore.entities.Role;
import edu.prljic.puzzlestore.entities.User;
import edu.prljic.puzzlestore.enums.Category;
import edu.prljic.puzzlestore.enums.Difficulty;
import edu.prljic.puzzlestore.repositories.ManufacturerRepository;
import edu.prljic.puzzlestore.repositories.ProductRepository;
import edu.prljic.puzzlestore.repositories.RoleRepository;
import edu.prljic.puzzlestore.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
    private final ManufacturerRepository manufacturerRepository;
    private final ProductRepository productRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(ManufacturerRepository manufacturerRepository, ProductRepository productRepository,
                           RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.manufacturerRepository = manufacturerRepository;
        this.productRepository = productRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Seed Roles
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));
        roleRepository.findByName("ROLE_CUSTOMER").orElseGet(() -> roleRepository.save(new Role("ROLE_CUSTOMER")));

        // Skip if already initialized
        if (userRepository.findByEmail("admin.user@gmail.com").isPresent()) {
            System.out.println("Database already initialized, skipping init.");
            return;
        }

        // Seed Admin User
        if (userRepository.findByEmail("admin.user@gmail.com").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin.user@gmail.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(adminRole);
            // Optionally set first/last names if required
            userRepository.save(admin);
        }

        // Seed Manufacturers from CSV
        if (manufacturerRepository.count() == 0) {
            ClassPathResource mfgResource = new ClassPathResource("static/seeds/wooden_puzzle_manufacturers.csv");
            try (BufferedReader br = new BufferedReader(new InputStreamReader(mfgResource.getInputStream()))) {
                String line;
                br.readLine();
                while ((line = br.readLine()) != null) {
                    // Split safely handling quotes around addresses
                    String[] tokens = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    Manufacturer mfg = new Manufacturer();
                    mfg.setName(tokens[0].replace("\"", ""));
                    mfg.setAddress(tokens[1].replace("\"", ""));
                    mfg.setContactPhone(tokens[2].replace("\"", ""));
                    mfg.setContactEmail(tokens[3].replace("\"", ""));
                    manufacturerRepository.save(mfg);
                }
            }
        }

        // Seed Products from CSV
        if (productRepository.count() == 0) {
            ClassPathResource prodResource = new ClassPathResource("static/seeds/wooden_puzzle_products.csv");
            try (BufferedReader br = new BufferedReader(new InputStreamReader(prodResource.getInputStream()))) {
                String line;
                br.readLine(); // Skip Header
                while ((line = br.readLine()) != null) {
                    String[] tokens = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                    Product product = new Product();
                    product.setProductCode(tokens[0].trim());
                    product.setName(tokens[1].trim());

                    // Match and link existing Manufacturer reference
                    Manufacturer mfg = manufacturerRepository.findByName(tokens[2].trim())
                            .orElseThrow(() -> new RuntimeException("Manufacturer not found: " + tokens[2]));
                    product.setManufacturer(mfg);

                    product.setNumberOfPieces(Integer.parseInt(tokens[3].trim()));
                    product.setDifficulty(Difficulty.valueOf(tokens[4].trim().toUpperCase()));

                    // Strip dollar sign
                    String cleanPrice = tokens[5].replace("$", "").trim();
                    String cleanWholesale = tokens[6].replace("$", "").trim();
                    product.setPrice(new BigDecimal(cleanPrice));
                    product.setWholesaleCost(new BigDecimal(cleanWholesale));

                    // Standardize enum formats (Sci-Fi -> SCI_FI)
                    String categoryToken = tokens[7].trim().toUpperCase().replace("-", "_");
                    product.setCategory(Category.valueOf(categoryToken));

                    product.setShortDescription(tokens[8].replace("\"", "").trim());
                    product.setLongDescription(tokens[9].replace("\"", "").trim());
                    product.setActive(true);

                    productRepository.save(product);
                }
            }
        }
    }
}
