package com.mjav.rubberband.config;

import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.Enquiry;
import com.mjav.rubberband.entity.Invoice;
import com.mjav.rubberband.entity.Product;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.SupportMessage;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.EnquiryRepository;
import com.mjav.rubberband.repository.InvoiceRepository;
import com.mjav.rubberband.repository.ProductRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import com.mjav.rubberband.repository.SupportMessageRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocalDataSeederTest {

    private static final String ADMIN_EMAIL = "venthanf@gmail.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private EnquiryRepository enquiryRepository;

    @Mock
    private QuotationRepository quotationRepository;

    @Mock
    private CustomerOrderRepository customerOrderRepository;

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private SupportMessageRepository supportMessageRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        when(productRepository.findBySlug(any())).thenReturn(Optional.empty());
    }

    @Test
    void runSeedsProductCatalog() {
        LocalDataSeeder seeder = createSeeder(false, "", "");

        seeder.run();

        verify(productRepository, times(8)).save(any(Product.class));
        verify(userRepository, times(0)).save(any(User.class));
    }

    @Test
    void runUpdatesExistingProductsWithoutCreatingDuplicates() {
        when(productRepository.findBySlug(any())).thenAnswer(invocation -> {
            Product product = new Product(
                    "Existing Product",
                    invocation.getArgument(0),
                    "Old description",
                    "Old colors",
                    "Old sizes",
                    "Old use",
                    "/assets/images/missing-product.png");
            return Optional.of(product);
        });

        LocalDataSeeder seeder = createSeeder(false, "", "");

        seeder.run();

        verify(productRepository, times(8)).save(any(Product.class));
    }

    @Test
    void runSeedsAdminAndCustomerUsersWhenLocalUserSeedingIsEnabled() {
        when(userRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.empty());
        when(userRepository.findByEmail("buyer@test.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerRepository.findByUser(any(User.class))).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Admin@12345")).thenReturn("encoded-admin-password");
        when(passwordEncoder.encode("Customer@12345")).thenReturn("encoded-customer-password");

        LocalDataSeeder seeder = createSeeder(true, "Admin@12345", "Customer@12345");

        seeder.run();

        verify(userRepository, times(2)).save(any(User.class));
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void runRefreshesExistingLocalDemoUserPasswords() {
        User adminUser = new User(
                "Old Admin",
                ADMIN_EMAIL,
                "old-admin-password",
                UserRole.STAFF);
        User customerUser = new User(
                "Old Buyer",
                "buyer@test.com",
                "old-customer-password",
                UserRole.CUSTOMER);
        Customer customer = new Customer(customerUser, "Test Buyer Wholesale", "Wholesaler");

        when(userRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(adminUser));
        when(userRepository.findByEmail("buyer@test.com")).thenReturn(Optional.of(customerUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(passwordEncoder.encode("Admin@12345")).thenReturn("encoded-admin-password");
        when(passwordEncoder.encode("Customer@12345")).thenReturn("encoded-customer-password");
        when(customerRepository.findByUser(customerUser)).thenReturn(Optional.of(customer));

        LocalDataSeeder seeder = createSeeder(true, "Admin@12345", "Customer@12345");

        seeder.run();

        verify(userRepository).save(argThat(user ->
                user.getEmail().equals(ADMIN_EMAIL)
                        && user.getPassword().equals("encoded-admin-password")
                        && user.getRole() == UserRole.ADMIN
                        && user.isActive()));
        verify(userRepository).save(argThat(user ->
                user.getEmail().equals("buyer@test.com")
                        && user.getPassword().equals("encoded-customer-password")
                        && user.getRole() == UserRole.CUSTOMER
                        && user.isActive()));
    }

    @Test
    void runSeedsDemoHistoryForExistingLocalCustomer() {
        User customerUser = new User(
                "Test Buyer",
                "buyer@test.com",
                "encoded-customer-password",
                UserRole.CUSTOMER);
        Customer customer = new Customer(customerUser, "Test Buyer Wholesale", "Wholesaler");

        when(userRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(new User(
                "MJAV Admin",
                ADMIN_EMAIL,
                "encoded-admin-password",
                UserRole.ADMIN)));
        when(userRepository.findByEmail("buyer@test.com")).thenReturn(Optional.of(customerUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(passwordEncoder.encode("Admin@12345")).thenReturn("encoded-admin-password");
        when(passwordEncoder.encode("Customer@12345")).thenReturn("encoded-customer-password");
        when(customerRepository.findByUser(customerUser)).thenReturn(Optional.of(customer));
        when(enquiryRepository.save(any(Enquiry.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(quotationRepository.save(any(Quotation.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerOrderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LocalDataSeeder seeder = createSeeder(true, "Admin@12345", "Customer@12345");

        seeder.run();

        verify(enquiryRepository).save(any(Enquiry.class));
        verify(quotationRepository).save(any(Quotation.class));
        verify(customerOrderRepository).save(any(CustomerOrder.class));
        verify(invoiceRepository).save(any(Invoice.class));
        verify(supportMessageRepository).save(any(SupportMessage.class));
    }

    @Test
    void runRejectsMissingAdminPasswordWhenLocalUserSeedingIsEnabled() {
        LocalDataSeeder seeder = createSeeder(true, "", "");

        assertThrows(IllegalStateException.class, seeder::run);
    }

    @Test
    void runRejectsMissingCustomerPasswordWhenLocalUserSeedingIsEnabled() {
        LocalDataSeeder seeder = createSeeder(true, "Admin@12345", "");

        assertThrows(IllegalStateException.class, seeder::run);
    }

    private LocalDataSeeder createSeeder(boolean seedLocalUsers, String adminPassword, String customerPassword) {
        return new LocalDataSeeder(
                userRepository,
                customerRepository,
                enquiryRepository,
                quotationRepository,
                customerOrderRepository,
                invoiceRepository,
                supportMessageRepository,
                productRepository,
                passwordEncoder,
                seedLocalUsers,
                ADMIN_EMAIL,
                adminPassword,
                customerPassword);
    }
}
