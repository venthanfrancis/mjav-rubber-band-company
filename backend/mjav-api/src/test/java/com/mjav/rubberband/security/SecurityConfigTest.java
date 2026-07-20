package com.mjav.rubberband.security;

import com.mjav.rubberband.controller.AdminCustomerController;
import com.mjav.rubberband.controller.AdminEnquiryController;
import com.mjav.rubberband.controller.AdminAccountApprovalController;
import com.mjav.rubberband.controller.AdminProductController;
import com.mjav.rubberband.controller.AdminSupportMessageController;
import com.mjav.rubberband.controller.AdminUserController;
import com.mjav.rubberband.controller.AuthController;
import com.mjav.rubberband.controller.CustomerController;
import com.mjav.rubberband.controller.EnquiryController;
import com.mjav.rubberband.controller.HealthController;
import com.mjav.rubberband.controller.PasswordResetController;
import com.mjav.rubberband.controller.ProductController;
import com.mjav.rubberband.controller.RegistrationController;
import com.mjav.rubberband.dto.AdminCustomerResponseDto;
import com.mjav.rubberband.dto.AdminUserResponseDto;
import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.dto.LoginResponseDto;
import com.mjav.rubberband.dto.PasswordResetResponseDto;
import com.mjav.rubberband.dto.PendingAccountResponseDto;
import com.mjav.rubberband.dto.ProductResponseDto;
import com.mjav.rubberband.dto.RegistrationResponseDto;
import com.mjav.rubberband.dto.SupportMessageResponseDto;
import com.mjav.rubberband.enums.UserAccountStatus;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.entity.SupportMessageStatus;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.UserRepository;
import com.mjav.rubberband.service.AuthService;
import com.mjav.rubberband.service.CustomerOrderService;
import com.mjav.rubberband.service.CustomerHistoryService;
import com.mjav.rubberband.service.CustomerService;
import com.mjav.rubberband.service.EnquiryService;
import com.mjav.rubberband.service.InvoicePdfService;
import com.mjav.rubberband.service.InvoiceService;
import com.mjav.rubberband.service.PasswordResetService;
import com.mjav.rubberband.service.ProductCataloguePdfService;
import com.mjav.rubberband.service.ProductService;
import com.mjav.rubberband.service.QuotationService;
import com.mjav.rubberband.service.SupportMessageService;
import com.mjav.rubberband.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AdminAccountApprovalController.class,
        AdminCustomerController.class,
        AdminEnquiryController.class,
        AdminProductController.class,
        AdminSupportMessageController.class,
        AdminUserController.class,
        AuthController.class,
        CustomerController.class,
        EnquiryController.class,
        HealthController.class,
        PasswordResetController.class,
        ProductController.class,
        RegistrationController.class,
}, excludeAutoConfiguration = UserDetailsServiceAutoConfiguration.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private PasswordResetService passwordResetService;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private CustomerHistoryService customerHistoryService;

    @MockitoBean
    private EnquiryService enquiryService;

    @MockitoBean
    private QuotationService quotationService;

    @MockitoBean
    private CustomerOrderService customerOrderService;

    @MockitoBean
    private InvoiceService invoiceService;

    @MockitoBean
    private InvoicePdfService invoicePdfService;

    @MockitoBean
    private SupportMessageService supportMessageService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ProductCataloguePdfService productCataloguePdfService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @Test
    void unauthenticatedUserCannotAccessAdminCustomerEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerUserCannotAccessAdminCustomerEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCanAccessAdminCustomerEndpoint() throws Exception {
        AdminCustomerResponseDto customer = new AdminCustomerResponseDto(
                1L,
                10L,
                "MJAV Wholesale Buyer",
                "Test Customer",
                "customer@mjav.ca",
                "4165550101",
                "Wholesaler",
                true,
                LocalDateTime.of(2026, 1, 15, 10, 30));

        when(customerService.getAllCustomersForAdmin()).thenReturn(List.of(customer));

        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerId").value(1L))
                .andExpect(jsonPath("$[0].companyName").value("MJAV Wholesale Buyer"))
                .andExpect(jsonPath("$[0].email").value("customer@mjav.ca"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffUserCanAccessAdminCustomerEndpoint() throws Exception {
        when(customerService.getAllCustomersForAdmin()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffUserCannotAccessAdminUserManagementEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCanAccessAdminUserManagementEndpoint() throws Exception {
        AdminUserResponseDto user = new AdminUserResponseDto(
                10L,
                "Admin User",
                "admin@mjav.ca",
                UserRole.ADMIN,
                true,
                UserAccountStatus.APPROVED,
                LocalDateTime.of(2026, 1, 15, 10, 30));

        when(userService.getAllUsersForAdmin()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(10L))
                .andExpect(jsonPath("$[0].email").value("admin@mjav.ca"))
                .andExpect(jsonPath("$[0].role").value("ADMIN"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffUserCannotAccessAdminProductManagementEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/products"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCanAccessAdminProductManagementEndpoint() throws Exception {
        ProductResponseDto product = new ProductResponseDto(
                1L,
                "Natural Rubber Band",
                "natural-rubber-band",
                "Bulk natural rubber bands for wholesale buyers.",
                "Natural",
                "Medium, Large",
                "Packaging, Bundling",
                "/assets/images/rubber-band-product.png",
                true);

        when(productService.getAllProductsForAdmin()).thenReturn(List.of(product));

        mockMvc.perform(get("/api/admin/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].productName").value("Natural Rubber Band"))
                .andExpect(jsonPath("$[0].slug").value("natural-rubber-band"));
    }

    @Test
    void unauthenticatedUserCannotAccessCustomerProfileEndpoint() throws Exception {
        mockMvc.perform(get("/api/customers/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedUserCannotUpdateCustomerProfileEndpoint() throws Exception {
        mockMvc.perform(put("/api/customers/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "customer@mjav.ca", roles = "CUSTOMER")
    void customerUserCanAccessCustomerProfileEndpoint() throws Exception {
        CustomerResponseDto customer = new CustomerResponseDto(
                1L,
                10L,
                "Test Customer",
                "customer@mjav.ca",
                "MJAV Wholesale Buyer",
                "Wholesaler",
                "4165550101",
                "100 Supply Road",
                null,
                "Toronto",
                "ON",
                "M1A 1A1",
                "Canada",
                true,
                LocalDateTime.of(2026, 1, 15, 10, 30));

        when(customerService.getCurrentCustomerProfile("customer@mjav.ca")).thenReturn(customer);

        mockMvc.perform(get("/api/customers/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.companyName").value("MJAV Wholesale Buyer"))
                .andExpect(jsonPath("$.email").value("customer@mjav.ca"));
    }

    @Test
    @WithMockUser(username = "customer@mjav.ca", roles = "CUSTOMER")
    void customerUserCanUpdateOwnProfileEndpoint() throws Exception {
        CustomerResponseDto customer = new CustomerResponseDto(
                1L,
                10L,
                "Test Customer",
                "customer@mjav.ca",
                "Updated Wholesale Buyer",
                "Distributor",
                "4165550199",
                "200 Supply Road",
                null,
                "Mississauga",
                "ON",
                "L5A 1A1",
                "Canada",
                true,
                LocalDateTime.of(2026, 1, 15, 10, 30));

        when(customerService.updateCurrentCustomerProfile(
                org.mockito.ArgumentMatchers.eq("customer@mjav.ca"),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(customer);

        String requestBody = """
                {
                  "companyName": "Updated Wholesale Buyer",
                  "companyType": "Distributor",
                  "phone": "4165550199",
                  "addressLine1": "200 Supply Road",
                  "addressLine2": "",
                  "city": "Mississauga",
                  "province": "ON",
                  "postalCode": "L5A 1A1",
                  "country": "Canada"
                }
                """;

        mockMvc.perform(put("/api/customers/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Updated Wholesale Buyer"))
                .andExpect(jsonPath("$.companyType").value("Distributor"))
                .andExpect(jsonPath("$.email").value("customer@mjav.ca"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCannotAccessCustomerProfileEndpoint() throws Exception {
        mockMvc.perform(get("/api/customers/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCannotUpdateCustomerProfileEndpoint() throws Exception {
        mockMvc.perform(put("/api/customers/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffUserCannotAccessCustomerProfileEndpoint() throws Exception {
        mockMvc.perform(get("/api/customers/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedUserCannotCreateCustomerPortalEnquiry() throws Exception {
        mockMvc.perform(post("/api/customers/me/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCannotCreateCustomerPortalEnquiry() throws Exception {
        mockMvc.perform(post("/api/customers/me/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedUserCannotCreateCustomerSupportMessage() throws Exception {
        mockMvc.perform(post("/api/customers/me/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "customer@mjav.ca", roles = "CUSTOMER")
    void customerUserCanCreateOwnSupportMessage() throws Exception {
        SupportMessageResponseDto message = new SupportMessageResponseDto(
                1L,
                25L,
                "Delivery support",
                "Please confirm the delivery schedule.",
                SupportMessageStatus.OPEN,
                LocalDateTime.of(2026, 1, 15, 10, 30));

        when(supportMessageService.createCurrentCustomerMessage(
                org.mockito.ArgumentMatchers.eq("customer@mjav.ca"),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(message);

        String requestBody = """
                {
                  "subject": "Delivery support",
                  "message": "Please confirm the delivery schedule."
                }
                """;

        mockMvc.perform(post("/api/customers/me/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").value("Delivery support"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCannotCreateCustomerSupportMessage() throws Exception {
        mockMvc.perform(post("/api/customers/me/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerUserCannotAccessAdminReports() throws Exception {
        mockMvc.perform(get("/api/admin/reports/summary"))
                .andExpect(status().isForbidden());
    }

    @Test
    void publicUserCanAccessHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("MJAV API is running"));
    }

    @Test
    void publicUserIsNotBlockedFromActuatorHealthEndpoint() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isNotFound());
    }

    @Test
    void corsConfigurationAllowsConfiguredLocalFrontendOrigin() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/products");

        CorsConfiguration configuration = corsConfigurationSource.getCorsConfiguration(request);

        assertTrue(configuration.getAllowedOrigins().contains("http://localhost:4200"));
        assertTrue(configuration.getAllowedMethods().contains("GET"));
        assertTrue(configuration.getAllowedHeaders().contains("Authorization"));
    }

    @Test
    void sampleUserEndpointIsNotPublic() throws Exception {
        mockMvc.perform(get("/api/users/sample-admin"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sampleCustomerEndpointIsNotPublic() throws Exception {
        mockMvc.perform(get("/api/customers/sample"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicUserCanAccessProductListEndpoint() throws Exception {
        ProductResponseDto product = new ProductResponseDto(
                1L,
                "Natural Rubber Band",
                "natural-rubber-band",
                "Bulk natural rubber bands for wholesale buyers.",
                "Natural",
                "Medium, Large",
                "Packaging, Bundling",
                "/assets/images/rubber-band-product.png",
                true);

        when(productService.searchActiveProducts(any(), any(), any(), any())).thenReturn(List.of(product));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].productName").value("Natural Rubber Band"))
                .andExpect(jsonPath("$[0].slug").value("natural-rubber-band"));
    }

    @Test
    void publicUserCanAccessProductDetailsEndpoint() throws Exception {
        ProductResponseDto product = new ProductResponseDto(
                1L,
                "Natural Rubber Band",
                "natural-rubber-band",
                "Bulk natural rubber bands for wholesale buyers.",
                "Natural",
                "Medium, Large",
                "Packaging, Bundling",
                "/assets/images/rubber-band-product.png",
                true);

        when(productService.getProductBySlug("natural-rubber-band")).thenReturn(product);

        mockMvc.perform(get("/api/products/natural-rubber-band"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.productName").value("Natural Rubber Band"))
                .andExpect(jsonPath("$.slug").value("natural-rubber-band"));
    }

    @Test
    void publicUserCanDownloadProductCatalogue() throws Exception {
        byte[] pdf = "%PDF test".getBytes(java.nio.charset.StandardCharsets.US_ASCII);

        when(productService.getActiveProducts()).thenReturn(List.of());
        when(productCataloguePdfService.generateCataloguePdf(List.of())).thenReturn(pdf);

        mockMvc.perform(get("/api/products/catalogue.pdf"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdf));
    }

    @Test
    void publicUserCanCreateEnquiry() throws Exception {
        EnquiryResponseDto enquiry = new EnquiryResponseDto(
                1L,
                null,
                "Test Buyer",
                "ABC Wholesale Ltd",
                "buyer@abcwholesale.ca",
                "4165550101",
                "Wholesaler",
                "Natural Rubber Band - 2 tons",
                "Please send wholesale pricing.",
                List.of(),
                EnquiryStatus.NEW,
                LocalDateTime.of(2026, 1, 15, 10, 30));

        when(enquiryService.createEnquiry(org.mockito.ArgumentMatchers.any())).thenReturn(enquiry);

        String requestBody = """
                {
                  "fullName": "Test Buyer",
                  "companyName": "ABC Wholesale Ltd",
                  "emailAddress": "buyer@abcwholesale.ca",
                  "phoneNumber": "4165550101",
                  "companyType": "Wholesaler",
                  "productsRequired": "Natural Rubber Band - 2 tons",
                  "message": "Please send wholesale pricing."
                }
                """;

        mockMvc.perform(post("/api/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.companyName").value("ABC Wholesale Ltd"))
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerUserCannotReadAllEnquiries() throws Exception {
        mockMvc.perform(get("/api/admin/enquiries"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCanReadAllEnquiries() throws Exception {
        when(enquiryService.getAllEnquiriesForAdmin()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/enquiries"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffUserCanReadAllEnquiries() throws Exception {
        when(enquiryService.getAllEnquiriesForAdmin()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/enquiries"))
                .andExpect(status().isOk());
    }

    @Test
    void publicUserCanLogin() throws Exception {
        LoginResponseDto response = new LoginResponseDto(
                10L,
                "Admin User",
                "admin@mjav.ca",
                UserRole.ADMIN,
                "Login successful",
                "sample-jwt-token");

        when(authService.login(org.mockito.ArgumentMatchers.any())).thenReturn(response);

        String requestBody = """
                {
                  "email": "admin@mjav.ca",
                  "password": "Admin@12345"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(10L))
                .andExpect(jsonPath("$.email").value("admin@mjav.ca"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.token").value("sample-jwt-token"));
    }

    @Test
    void publicUserCanRegisterCustomerAccount() throws Exception {
        RegistrationResponseDto response = new RegistrationResponseDto(
                "Your account has been created successfully and is waiting for admin approval. You can close this page. We will notify you after your account is approved.");

        when(userService.registerCustomerAccount(org.mockito.ArgumentMatchers.any())).thenReturn(response);

        String requestBody = """
                {
                  "companyName": "ABC Wholesale Ltd",
                  "fullName": "Test Buyer",
                  "email": "buyer@abcwholesale.ca",
                  "phoneNumber": "4165550101",
                  "password": "Customer@12345",
                  "confirmPassword": "Customer@12345"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(
                        "Your account has been created successfully and is waiting for admin approval. You can close this page. We will notify you after your account is approved."));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffUserCannotAccessPendingAccountApprovals() throws Exception {
        mockMvc.perform(get("/api/admin/account-approvals/pending"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerUserCannotApproveAccount() throws Exception {
        mockMvc.perform(patch("/api/admin/account-approvals/10/approve"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCanAccessPendingAccountApprovals() throws Exception {
        PendingAccountResponseDto account = new PendingAccountResponseDto(
                10L,
                25L,
                "ABC Wholesale Ltd",
                "Test Buyer",
                "buyer@abcwholesale.ca",
                "4165550101",
                UserAccountStatus.PENDING,
                LocalDateTime.of(2026, 1, 15, 10, 30));

        when(userService.getPendingCustomerAccountsForAdmin()).thenReturn(List.of(account));

        mockMvc.perform(get("/api/admin/account-approvals/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(10L))
                .andExpect(jsonPath("$[0].accountStatus").value("PENDING"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUserCanApprovePendingAccount() throws Exception {
        PendingAccountResponseDto account = new PendingAccountResponseDto(
                10L,
                25L,
                "ABC Wholesale Ltd",
                "Test Buyer",
                "buyer@abcwholesale.ca",
                "4165550101",
                UserAccountStatus.APPROVED,
                LocalDateTime.of(2026, 1, 15, 10, 30));

        when(userService.approveCustomerAccountForAdmin(10L)).thenReturn(account);

        mockMvc.perform(patch("/api/admin/account-approvals/10/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountStatus").value("APPROVED"));
    }

    @Test
    void publicUserCanRequestPasswordReset() throws Exception {
        PasswordResetResponseDto response = new PasswordResetResponseDto("Password reset link sent.");

        when(passwordResetService.requestPasswordReset(org.mockito.ArgumentMatchers.any())).thenReturn(response);

        String requestBody = """
                {
                  "email": "buyer@test.com"
                }
                """;

        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset link sent."));
    }

    @Test
    void publicUserCanResetPassword() throws Exception {
        PasswordResetResponseDto response = new PasswordResetResponseDto("Password changed successfully.");

        when(passwordResetService.resetPassword(org.mockito.ArgumentMatchers.any())).thenReturn(response);

        String requestBody = """
                {
                  "token": "sample-reset-token",
                  "newPassword": "NewPassword123",
                  "confirmPassword": "NewPassword123"
                }
                """;

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully."));
    }
}
