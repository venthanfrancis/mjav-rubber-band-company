package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateEnquiryRequestDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.entity.Enquiry;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.EnquiryRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnquiryServiceTest {

    @Mock
    private EnquiryRepository enquiryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private EnquiryService enquiryService;

    @BeforeEach
    void setUp() {
        enquiryService = new EnquiryService(
                enquiryRepository,
                userRepository,
                customerRepository,
                customerService,
                passwordEncoder);
    }

    @Test
    void createEnquirySavesPublicEnquiryWithNewStatus() {
        CreateEnquiryRequestDto requestDto = createRequestDto();

        when(enquiryRepository.save(any(Enquiry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EnquiryResponseDto response = enquiryService.createEnquiry(requestDto);

        ArgumentCaptor<Enquiry> enquiryCaptor = ArgumentCaptor.forClass(Enquiry.class);
        verify(enquiryRepository).save(enquiryCaptor.capture());

        Enquiry savedEnquiry = enquiryCaptor.getValue();

        assertEquals("Raj Kumar", savedEnquiry.getFullName());
        assertEquals("Maple Packaging Ltd", savedEnquiry.getCompanyName());
        assertEquals("raj@maplepackaging.ca", savedEnquiry.getEmailAddress());
        assertEquals("416-555-0199", savedEnquiry.getPhoneNumber());
        assertEquals("Wholesaler", savedEnquiry.getCompanyType());
        assertEquals("Natural Rubber Band, Red Rubber Band - 3 tons", savedEnquiry.getProductsRequired());
        assertEquals("Need monthly wholesale supply.", savedEnquiry.getMessage());
        assertEquals(EnquiryStatus.NEW, savedEnquiry.getStatus());

        assertEquals("Raj Kumar", response.getFullName());
        assertEquals("Maple Packaging Ltd", response.getCompanyName());
        assertEquals("raj@maplepackaging.ca", response.getEmailAddress());
        assertEquals("416-555-0199", response.getPhoneNumber());
        assertEquals("Wholesaler", response.getCompanyType());
        assertEquals("Natural Rubber Band, Red Rubber Band - 3 tons", response.getProductsRequired());
        assertEquals("Need monthly wholesale supply.", response.getMessage());
        assertEquals(EnquiryStatus.NEW, response.getStatus());
    }

    private CreateEnquiryRequestDto createRequestDto() {
        CreateEnquiryRequestDto requestDto = new CreateEnquiryRequestDto();

        ReflectionTestUtils.setField(requestDto, "fullName", "Raj Kumar");
        ReflectionTestUtils.setField(requestDto, "companyName", "Maple Packaging Ltd");
        ReflectionTestUtils.setField(requestDto, "emailAddress", "raj@maplepackaging.ca");
        ReflectionTestUtils.setField(requestDto, "phoneNumber", "416-555-0199");
        ReflectionTestUtils.setField(requestDto, "companyType", "Wholesaler");
        ReflectionTestUtils.setField(
                requestDto,
                "productsRequired",
                "Natural Rubber Band, Red Rubber Band - 3 tons");
        ReflectionTestUtils.setField(requestDto, "message", "Need monthly wholesale supply.");

        return requestDto;
    }
}
