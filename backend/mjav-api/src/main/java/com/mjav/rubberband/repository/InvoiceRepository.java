package com.mjav.rubberband.repository;

import com.mjav.rubberband.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
