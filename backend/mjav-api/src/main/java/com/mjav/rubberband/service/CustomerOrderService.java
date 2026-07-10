package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.OrderResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerOrderService {

    private final CustomerOrderRepository customerOrderRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public CustomerOrderService(
            CustomerOrderRepository customerOrderRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository) {
        this.customerOrderRepository = customerOrderRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }

    public List<OrderResponseDto> getCurrentCustomerOrders(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer = customerRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Customer profile not found"));

        return customerOrderRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public List<OrderResponseDto> getAllOrdersForAdmin() {
        return customerOrderRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public OrderResponseDto getOrderByIdForAdmin(Long orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return mapToResponseDto(order);
    }

    public OrderResponseDto updateOrderStatusForAdmin(Long orderId, OrderStatus status) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);

        CustomerOrder savedOrder = customerOrderRepository.save(order);

        return mapToResponseDto(savedOrder);
    }

    private OrderResponseDto mapToResponseDto(CustomerOrder order) {
        return new OrderResponseDto(
                order.getId(),
                order.getCustomerId(),
                order.getQuotationId(),
                order.getOrderNumber(),
                order.getProductsOrdered(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getStatus(),
                order.getDeliveryNotes(),
                order.getCreatedAt());
    }
}
