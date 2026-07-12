package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateOrderRequestDto;
import com.mjav.rubberband.dto.CreateOrderLineItemDto;
import com.mjav.rubberband.dto.OrderLineItemResponseDto;
import com.mjav.rubberband.dto.OrderResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.OrderLineItem;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerOrderService {

    private final CustomerOrderRepository customerOrderRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final QuotationRepository quotationRepository;

    public CustomerOrderService(
            CustomerOrderRepository customerOrderRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository,
            QuotationRepository quotationRepository) {
        this.customerOrderRepository = customerOrderRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.quotationRepository = quotationRepository;
    }

    public List<OrderResponseDto> getCurrentCustomerOrders(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Customer customer = customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));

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

    public OrderResponseDto createOrderForAdmin(CreateOrderRequestDto requestDto) {
        customerRepository.findById(requestDto.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        Quotation quotation = quotationRepository.findById(requestDto.getQuotationId())
                .orElseThrow(() -> new NotFoundException("Quotation not found"));

        if (!quotation.getCustomerId().equals(requestDto.getCustomerId())) {
            throw new BadRequestException("Quotation does not belong to customer");
        }

        CustomerOrder order = new CustomerOrder(
                requestDto.getCustomerId(),
                requestDto.getQuotationId(),
                requestDto.getOrderNumber(),
                requestDto.getProductsOrdered(),
                requestDto.getTotalAmount(),
                requestDto.getCurrency(),
                requestDto.getStatus(),
                requestDto.getDeliveryNotes());

        if (requestDto.getLineItems() != null) {
            requestDto.getLineItems()
                    .stream()
                    .map(this::mapToLineItem)
                    .forEach(order::addLineItem);
        }

        CustomerOrder savedOrder = customerOrderRepository.save(order);

        return mapToResponseDto(savedOrder);
    }

    public OrderResponseDto getOrderByIdForAdmin(Long orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        return mapToResponseDto(order);
    }

    public OrderResponseDto updateOrderStatusForAdmin(Long orderId, OrderStatus status) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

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
                order.getLineItems()
                        .stream()
                        .map(this::mapToLineItemResponseDto)
                        .toList(),
                order.getCreatedAt());
    }

    private OrderLineItem mapToLineItem(CreateOrderLineItemDto lineItemDto) {
        return new OrderLineItem(
                lineItemDto.getProductName(),
                lineItemDto.getColor(),
                lineItemDto.getSize(),
                lineItemDto.getQuantity(),
                lineItemDto.getUnitPrice(),
                lineItemDto.getLineTotal());
    }

    private OrderLineItemResponseDto mapToLineItemResponseDto(OrderLineItem lineItem) {
        return new OrderLineItemResponseDto(
                lineItem.getId(),
                lineItem.getProductName(),
                lineItem.getColor(),
                lineItem.getSize(),
                lineItem.getQuantity(),
                lineItem.getUnitPrice(),
                lineItem.getLineTotal());
    }
}
