package com.mjav.rubberband.repository;

import com.mjav.rubberband.entity.Quotation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuotationRepository extends JpaRepository<Quotation, Long> {

    List<Quotation> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
