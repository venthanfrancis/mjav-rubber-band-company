package com.mjav.rubberband.repository;

import com.mjav.rubberband.entity.Invoice;
import com.mjav.rubberband.entity.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    long countByStatus(InvoiceStatus status);

    List<Invoice> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Invoice> findByStatusInOrderByDueDateAsc(List<InvoiceStatus> statuses);
}
