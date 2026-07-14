package com.mjav.rubberband.security;

import com.mjav.rubberband.controller.AdminCustomerController;
import com.mjav.rubberband.controller.AdminEnquiryController;
import com.mjav.rubberband.controller.AdminSupportMessageController;
import com.mjav.rubberband.controller.AuthController;
import com.mjav.rubberband.controller.CustomerController;
import com.mjav.rubberband.controller.EnquiryController;
import com.mjav.rubberband.controller.HealthController;
import com.mjav.rubberband.controller.ProductController;
import com.mjav.rubberband.dto.AdminCustomerResponseDto;
import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.dto.LoginResponseDto;
import com.mjav.rubberband.dto.ProductResponseDto;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.UserRepository;
import com.mjav.rubberband.service.AuthService;
import com.mjav.rubberband.service.CustomerOrderService;
import com.mjav.rubberband.service.CustomerHistoryService;
import com.mjav.rubberband.service.CustomerService;
import com.mjav.rubberband.service.EnquiryService;
import com.mjav.rubberband.service.InvoicePdfService;
import com.mjav.rubberband.service.InvoiceService;
import com.mjav.rubberband.service.ProductService;
import com.mjav.rubberband.service.QuotationService;
import com.mjav.rubberband.service.SupportMessageService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AdminCustomerController.class,
        AdminEnquiryController.class,
        AdminSupportMessageController.class,
        AuthController.class,
        CustomerController.class,
        EnquiryController.class,
        HealthController.class,
        ProductController.class
}, excludeAutoConfiguration = UserDetailsServiceAutoConfiguration.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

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
    private ProductService productService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void unauthenticatedUserCannotAccessAdminCustomerEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isForbidden());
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
    void unauthenticatedUserCannotAccessCustomerProfileEndpoint() throws Exception {
        mockMvc.perform(get("/api/customers/me"))
                .andExpect(status().isForbidden());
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
    @WithMockUser(roles = "ADMIN")
    void adminUserCannotAccessCustomerProfileEndpoint() throws Exception {
        mockMvc.perform(get("/api/customers/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffUserCannotAccessCustomerProfileEndpoint() throws Exception {
        mockMvc.perform(get("/api/customers/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    void publicUserCanAccessHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("MJAV API is running"));
    }

    @Test
    void sampleUserEndpointIsNotPublic() throws Exception {
        mockMvc.perform(get("/api/users/sample-admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    void sampleCustomerEndpointIsNotPublic() throws Exception {
        mockMvc.perform(get("/api/customers/sample"))
                .andExpect(status().isForbidden());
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

        when(productService.getActiveProducts()).thenReturn(List.of(product));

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
}
