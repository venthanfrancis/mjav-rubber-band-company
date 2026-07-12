package com.mjav.rubberband.config;

import com.mjav.rubberband.entity.Product;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.repository.ProductRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocalDataSeederTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        when(productRepository.existsBySlug(any())).thenReturn(false);
    }

    @Test
    void runSeedsProductCatalog() {
        LocalDataSeeder seeder = new LocalDataSeeder(
                userRepository,
                productRepository,
                passwordEncoder,
                false,
                "");

        seeder.run();

        verify(productRepository, times(8)).save(any(Product.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void runDoesNotDuplicateExistingProducts() {
        when(productRepository.existsBySlug(any())).thenReturn(true);

        LocalDataSeeder seeder = new LocalDataSeeder(
                userRepository,
                productRepository,
                passwordEncoder,
                false,
                "");

        seeder.run();

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void runSeedsAdminUserWhenLocalUserSeedingIsEnabled() {
        when(userRepository.existsByEmail("admin@mjav.ca")).thenReturn(false);
        when(passwordEncoder.encode("Admin@12345")).thenReturn("encoded-password");

        LocalDataSeeder seeder = new LocalDataSeeder(
                userRepository,
                productRepository,
                passwordEncoder,
                true,
                "Admin@12345");

        seeder.run();

        verify(userRepository).save(any(User.class));
    }

    @Test
    void runRejectsMissingAdminPasswordWhenLocalUserSeedingIsEnabled() {
        LocalDataSeeder seeder = new LocalDataSeeder(
                userRepository,
                productRepository,
                passwordEncoder,
                true,
                "");

        assertThrows(IllegalStateException.class, seeder::run);
    }
}
