package com.mjav.rubberband.repository;

import com.mjav.rubberband.entity.Enquiry;
import com.mjav.rubberband.entity.EnquiryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    List<Enquiry> findByStatus(EnquiryStatus status);

    long countByStatus(EnquiryStatus status);

    List<Enquiry> findByCustomerId(Long customerId);

    List<Enquiry> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
