package com.mjav.rubberband.config;

import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.Enquiry;
import com.mjav.rubberband.entity.EnquiryProductItem;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.entity.Invoice;
import com.mjav.rubberband.entity.InvoiceLineItem;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.entity.OrderLineItem;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.Product;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.QuotationLineItem;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.entity.SupportMessage;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserAccountStatus;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.EnquiryRepository;
import com.mjav.rubberband.repository.InvoiceRepository;
import com.mjav.rubberband.repository.ProductRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import com.mjav.rubberband.repository.SupportMessageRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class LocalDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final EnquiryRepository enquiryRepository;
    private final QuotationRepository quotationRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final InvoiceRepository invoiceRepository;
    private final SupportMessageRepository supportMessageRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedLocalUsers;
    private final String adminEmail;
    private final String adminPassword;
    private final String customerPassword;

    public LocalDataSeeder(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            EnquiryRepository enquiryRepository,
            QuotationRepository quotationRepository,
            CustomerOrderRepository customerOrderRepository,
            InvoiceRepository invoiceRepository,
            SupportMessageRepository supportMessageRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder,
            @Value("${mjav.seed.local-users:false}") boolean seedLocalUsers,
            @Value("${mjav.seed.admin-email:venthanf@gmail.com}") String adminEmail,
            @Value("${mjav.seed.admin-password:}") String adminPassword,
            @Value("${mjav.seed.customer-password:}") String customerPassword) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.enquiryRepository = enquiryRepository;
        this.quotationRepository = quotationRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.invoiceRepository = invoiceRepository;
        this.supportMessageRepository = supportMessageRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedLocalUsers = seedLocalUsers;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.customerPassword = customerPassword;
    }

    @Override
    public void run(String... args) {
        seedProducts();

        if (!seedLocalUsers) {
            return;
        }

        if (adminEmail == null || adminEmail.isBlank()) {
            throw new IllegalStateException("MJAV_ADMIN_EMAIL is required when local user seeding is enabled");
        }

        if (adminPassword == null || adminPassword.isBlank()) {
            throw new IllegalStateException("MJAV_ADMIN_PASSWORD is required when local user seeding is enabled");
        }

        if (customerPassword == null || customerPassword.isBlank()) {
            throw new IllegalStateException("MJAV_CUSTOMER_PASSWORD is required when local user seeding is enabled");
        }

        seedOrRefreshLocalUser(
                "MJAV Admin",
                adminEmail.trim().toLowerCase(),
                adminPassword,
                UserRole.ADMIN);

        User customerUser = seedOrRefreshLocalUser(
                "Test Buyer",
                "buyer@test.com",
                customerPassword,
                UserRole.CUSTOMER);

        Customer customer = customerRepository.findByUser(customerUser)
                .orElseGet(() -> {
                    Customer newCustomer = new Customer(customerUser, "Test Buyer Wholesale", "Wholesaler");
                    newCustomer.setPhone("4165550111");
                    newCustomer.setCity("Toronto");
                    newCustomer.setProvince("Ontario");
                    newCustomer.setCountry("Canada");
                    customerRepository.save(newCustomer);
                    return newCustomer;
                });

        ensureDemoCustomerDetails(customer);
        seedDemoCustomerHistory(customer);
    }

    private User seedOrRefreshLocalUser(String fullName, String email, String rawPassword, UserRole role) {
        return userRepository.findByEmail(email)
                .map(existingUser -> refreshLocalUser(existingUser, fullName, rawPassword, role))
                .orElseGet(() -> userRepository.save(new User(
                                fullName,
                                email,
                                passwordEncoder.encode(rawPassword),
                                role)));
    }

    private User refreshLocalUser(User user, String fullName, String rawPassword, UserRole role) {
        user.setFullName(fullName);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setActive(true);
        user.setAccountStatus(UserAccountStatus.APPROVED);

        return userRepository.save(user);
    }

    private void ensureDemoCustomerDetails(Customer customer) {
        boolean changed = false;

        if (isBlank(customer.getPhone())) {
            customer.setPhone("4165550111");
            changed = true;
        }

        if (isBlank(customer.getCity())) {
            customer.setCity("Toronto");
            changed = true;
        }

        if (isBlank(customer.getProvince())) {
            customer.setProvince("Ontario");
            changed = true;
        }

        if (isBlank(customer.getCountry())) {
            customer.setCountry("Canada");
            changed = true;
        }

        if (changed) {
            customerRepository.save(customer);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private void seedDemoCustomerHistory(Customer customer) {
        String productsSummary = "Natural Rubber Band - Natural - Large - 2 tons";

        boolean alreadySeeded = enquiryRepository.findByCustomerId(customer.getId()).stream()
                .anyMatch(enquiry -> productsSummary.equals(enquiry.getProductsRequired()));

        if (alreadySeeded) {
            return;
        }

        Enquiry enquiry = new Enquiry(
                customer.getUser().getFullName(),
                customer.getCompanyName(),
                customer.getUser().getEmail(),
                customer.getPhone(),
                customer.getCompanyType(),
                productsSummary,
                "Please quote for recurring monthly wholesale supply.");
        enquiry.setCustomerId(customer.getId());
        enquiry.setStatus(EnquiryStatus.CONVERTED_TO_ORDER);
        enquiry.addProductItem(new EnquiryProductItem(
                "Natural Rubber Band",
                "Natural",
                "Large",
                "2 tons"));
        Enquiry savedEnquiry = enquiryRepository.save(enquiry);
        Long enquiryId = savedEnquiry != null ? savedEnquiry.getId() : enquiry.getId();

        BigDecimal totalAmount = new BigDecimal("8400.00");
        Quotation quotation = new Quotation(
                customer.getId(),
                enquiryId,
                "MJAV-QT-DEMO-1001",
                productsSummary,
                totalAmount,
                "CAD",
                QuotationStatus.ACCEPTED,
                "Demo wholesale quotation for customer portal testing.");
        quotation.addLineItem(new QuotationLineItem(
                "Natural Rubber Band",
                "Natural",
                "Large",
                "2 tons",
                totalAmount,
                totalAmount));
        Quotation savedQuotation = quotationRepository.save(quotation);
        Long quotationId = savedQuotation != null ? savedQuotation.getId() : quotation.getId();

        CustomerOrder order = new CustomerOrder(
                customer.getId(),
                quotationId,
                "MJAV-ORD-DEMO-1001",
                productsSummary,
                totalAmount,
                "CAD",
                OrderStatus.CONFIRMED,
                "Order confirmed. Bulk rubber bands are being prepared for warehouse dispatch.");
        order.addLineItem(new OrderLineItem(
                "Natural Rubber Band",
                "Natural",
                "Large",
                "2 tons",
                totalAmount,
                totalAmount));
        order.recordStatus(OrderStatus.CONFIRMED, "Demo order created from accepted quotation.");
        CustomerOrder savedOrder = customerOrderRepository.save(order);
        Long orderId = savedOrder != null ? savedOrder.getId() : order.getId();

        Invoice invoice = new Invoice(
                customer.getId(),
                orderId,
                "MJAV-INV-DEMO-1001",
                totalAmount,
                "CAD",
                InvoiceStatus.ISSUED,
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                "Demo invoice for wholesale rubber band order.");
        invoice.addLineItem(new InvoiceLineItem(
                "Natural Rubber Band",
                "Natural",
                "Large",
                "2 tons",
                totalAmount,
                totalAmount));
        invoiceRepository.save(invoice);

        supportMessageRepository.save(new SupportMessage(
                customer.getId(),
                "Confirm latest order timeline",
                "Can you confirm the latest order timeline for this wholesale shipment?"));
    }

    private void seedProducts() {
        String productImageUrl = "/assets/images/rubber-bands-hero.png";

        seedProduct(new Product(
                "DC Rubber Band",
                "dc-rubber-band",
                "Durable rubber bands for wholesale bundling and packaging operations.",
                "Natural, Red, White",
                "Medium, Large, Custom bulk sizes",
                "Wholesale packaging, bundling, industrial sorting",
                productImageUrl));

        seedProduct(new Product(
                "Natural Rubber Band",
                "natural-rubber-band",
                "Natural rubber bands supplied in bulk for wholesalers and distributors.",
                "Natural",
                "Small, Medium, Large, Custom bulk sizes",
                "Packaging suppliers, stationery wholesalers, business supply buyers",
                productImageUrl));

        seedProduct(new Product(
                "Center Line Rubber Band",
                "center-line-rubber-band",
                "Center line rubber bands for product identification, grouping, and sorting.",
                "Natural with center line, Color line options",
                "Medium, Large, Custom bulk sizes",
                "Sorting, bundling, wholesale packaging",
                productImageUrl));

        seedProduct(new Product(
                "White Rubber Band",
                "white-rubber-band",
                "White rubber bands for clean presentation and organized business packaging.",
                "White",
                "Medium, Large, Custom bulk sizes",
                "Retail backroom use, paper bundling, product grouping",
                productImageUrl));

        seedProduct(new Product(
                "Pure Rubber Band",
                "pure-rubber-band",
                "Pure rubber bands designed for high-volume business orders and reliable stretch.",
                "Natural",
                "Small, Medium, Large, Custom bulk sizes",
                "High-volume packaging, office supply wholesalers, distribution centers",
                productImageUrl));

        seedProduct(new Product(
                "Red Rubber Band",
                "red-rubber-band",
                "Red rubber bands for color-coded bundling and quick product identification.",
                "Red",
                "Medium, Large, Custom bulk sizes",
                "Color coding, inventory grouping, packaging operations",
                productImageUrl));

        seedProduct(new Product(
                "Plain Rubber Band",
                "plain-rubber-band",
                "Plain rubber bands for daily wholesale packaging and business supply needs.",
                "Natural, Assorted",
                "Small, Medium, Large, Custom bulk sizes",
                "General bundling, packaging, office wholesale supply",
                productImageUrl));

        seedProduct(new Product(
                "Silky Rubber Band",
                "silky-rubber-band",
                "Smooth-finish rubber bands for easy handling in repeated packaging workflows.",
                "Natural, Assorted",
                "Medium, Large, Custom bulk sizes",
                "Fast handling, repeat bundling, distribution operations",
                productImageUrl));
    }

    private void seedProduct(Product product) {
        productRepository.findBySlug(product.getSlug())
                .ifPresentOrElse(
                        existingProduct -> updateSeededProduct(existingProduct, product),
                        () -> productRepository.save(product));
    }

    private void updateSeededProduct(Product existingProduct, Product seededProduct) {
        existingProduct.setProductName(seededProduct.getProductName());
        existingProduct.setDescription(seededProduct.getDescription());
        existingProduct.setAvailableColors(seededProduct.getAvailableColors());
        existingProduct.setAvailableSizes(seededProduct.getAvailableSizes());
        existingProduct.setBestFor(seededProduct.getBestFor());
        existingProduct.setImageUrl(seededProduct.getImageUrl());
        existingProduct.setActive(true);
        productRepository.save(existingProduct);
    }
}
