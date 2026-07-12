package com.mjav.rubberband.config;

import com.mjav.rubberband.entity.Product;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.ProductRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class LocalDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedLocalUsers;
    private final String adminPassword;

    public LocalDataSeeder(
            UserRepository userRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder,
            @Value("${mjav.seed.local-users:false}") boolean seedLocalUsers,
            @Value("${mjav.seed.admin-password:}") String adminPassword) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedLocalUsers = seedLocalUsers;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        seedProducts();

        if (!seedLocalUsers) {
            return;
        }

        if (adminPassword == null || adminPassword.isBlank()) {
            throw new IllegalStateException("MJAV_ADMIN_PASSWORD is required when local user seeding is enabled");
        }

        if (userRepository.existsByEmail("admin@mjav.ca")) {
            return;
        }

        User adminUser = new User(
                "MJAV Admin",
                "admin@mjav.ca",
                passwordEncoder.encode(adminPassword),
                UserRole.ADMIN);

        userRepository.save(adminUser);
    }

    private void seedProducts() {
        seedProduct(new Product(
                "DC Rubber Band",
                "dc-rubber-band",
                "Durable rubber bands for wholesale bundling and packaging operations.",
                "Natural, Red, White",
                "Medium, Large, Custom bulk sizes",
                "Wholesale packaging, bundling, industrial sorting",
                "/assets/images/rubber-band-product.png"));

        seedProduct(new Product(
                "Natural Rubber Band",
                "natural-rubber-band",
                "Natural rubber bands supplied in bulk for wholesalers and distributors.",
                "Natural",
                "Small, Medium, Large, Custom bulk sizes",
                "Packaging suppliers, stationery wholesalers, business supply buyers",
                "/assets/images/rubber-band-product.png"));

        seedProduct(new Product(
                "Center Line Rubber Band",
                "center-line-rubber-band",
                "Center line rubber bands for product identification, grouping, and sorting.",
                "Natural with center line, Color line options",
                "Medium, Large, Custom bulk sizes",
                "Sorting, bundling, wholesale packaging",
                "/assets/images/rubber-band-product.png"));

        seedProduct(new Product(
                "White Rubber Band",
                "white-rubber-band",
                "White rubber bands for clean presentation and organized business packaging.",
                "White",
                "Medium, Large, Custom bulk sizes",
                "Retail backroom use, paper bundling, product grouping",
                "/assets/images/rubber-band-product.png"));

        seedProduct(new Product(
                "Pure Rubber Band",
                "pure-rubber-band",
                "Pure rubber bands designed for high-volume business orders and reliable stretch.",
                "Natural",
                "Small, Medium, Large, Custom bulk sizes",
                "High-volume packaging, office supply wholesalers, distribution centers",
                "/assets/images/rubber-band-product.png"));

        seedProduct(new Product(
                "Red Rubber Band",
                "red-rubber-band",
                "Red rubber bands for color-coded bundling and quick product identification.",
                "Red",
                "Medium, Large, Custom bulk sizes",
                "Color coding, inventory grouping, packaging operations",
                "/assets/images/rubber-band-product.png"));

        seedProduct(new Product(
                "Plain Rubber Band",
                "plain-rubber-band",
                "Plain rubber bands for daily wholesale packaging and business supply needs.",
                "Natural, Assorted",
                "Small, Medium, Large, Custom bulk sizes",
                "General bundling, packaging, office wholesale supply",
                "/assets/images/rubber-band-product.png"));

        seedProduct(new Product(
                "Silky Rubber Band",
                "silky-rubber-band",
                "Smooth-finish rubber bands for easy handling in repeated packaging workflows.",
                "Natural, Assorted",
                "Medium, Large, Custom bulk sizes",
                "Fast handling, repeat bundling, distribution operations",
                "/assets/images/rubber-band-product.png"));
    }

    private void seedProduct(Product product) {
        if (!productRepository.existsBySlug(product.getSlug())) {
            productRepository.save(product);
        }
    }
}
