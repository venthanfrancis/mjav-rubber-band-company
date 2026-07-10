package com.mjav.rubberband.repository;

import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.QuotationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuotationRepository extends JpaRepository<Quotation, Long> {

    long countByStatus(QuotationStatus status);

    List<Quotation> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
