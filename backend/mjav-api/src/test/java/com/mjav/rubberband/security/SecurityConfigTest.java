package com.mjav.rubberband.security;

import com.mjav.rubberband.controller.AdminCustomerController;
import com.mjav.rubberband.controller.CustomerController;
import com.mjav.rubberband.dto.AdminCustomerResponseDto;
import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.repository.UserRepository;
import com.mjav.rubberband.service.CustomerOrderService;
import com.mjav.rubberband.service.CustomerService;
import com.mjav.rubberband.service.EnquiryService;
import com.mjav.rubberband.service.InvoiceService;
import com.mjav.rubberband.service.QuotationService;
import com.mjav.rubberband.service.SupportMessageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AdminCustomerController.class, CustomerController.class})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private EnquiryService enquiryService;

    @MockitoBean
    private QuotationService quotationService;

    @MockitoBean
    private CustomerOrderService customerOrderService;

    @MockitoBean
    private InvoiceService invoiceService;

    @MockitoBean
    private SupportMessageService supportMessageService;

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
}
