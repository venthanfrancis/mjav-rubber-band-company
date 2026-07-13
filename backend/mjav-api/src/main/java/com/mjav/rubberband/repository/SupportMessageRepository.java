package com.mjav.rubberband.repository;

import com.mjav.rubberband.entity.SupportMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportMessageRepository extends JpaRepository<SupportMessage, Long> {

    List<SupportMessage> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<SupportMessage> findAllByOrderByCreatedAtDesc();
}
