package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateOrderRequestDto;
import com.mjav.rubberband.dto.CreateOrderLineItemDto;
import com.mjav.rubberband.dto.OrderLineItemResponseDto;
import com.mjav.rubberband.dto.OrderResponseDto;
import com.mjav.rubberband.dto.OrderStatusHistoryResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.OrderLineItem;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.OrderStatusHistory;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.QuotationLineItem;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import com.mjav.rubberband.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
        return customerOrderRepository.findAll(PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "createdAt")))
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

        order.recordStatus(requestDto.getStatus(), "Order created by admin.");

        CustomerOrder savedOrder = customerOrderRepository.save(order);

        return mapToResponseDto(savedOrder);
    }

    @Transactional
    public OrderResponseDto confirmQuotationForCurrentCustomer(Long quotationId, String email) {
        Customer customer = getCustomerByEmail(email);

        Quotation quotation = quotationRepository.findById(quotationId)
                .orElseThrow(() -> new NotFoundException("Quotation not found"));

        if (!quotation.getCustomerId().equals(customer.getId())) {
            throw new NotFoundException("Quotation not found");
        }

        return customerOrderRepository.findByQuotationId(quotationId)
                .map(this::mapToResponseDto)
                .orElseGet(() -> createOrderFromQuotation(quotation));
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
        order.recordStatus(status, "Order status updated by admin.");

        CustomerOrder savedOrder = customerOrderRepository.save(order);

        return mapToResponseDto(savedOrder);
    }

    public OrderResponseDto updateOrderForAdmin(Long orderId, CreateOrderRequestDto requestDto) {
        customerRepository.findById(requestDto.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        Quotation quotation = quotationRepository.findById(requestDto.getQuotationId())
                .orElseThrow(() -> new NotFoundException("Quotation not found"));

        if (!quotation.getCustomerId().equals(requestDto.getCustomerId())) {
            throw new BadRequestException("Quotation does not belong to customer");
        }

        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        OrderStatus previousStatus = order.getStatus();

        order.setCustomerId(requestDto.getCustomerId());
        order.setQuotationId(requestDto.getQuotationId());
        order.setOrderNumber(requestDto.getOrderNumber());
        order.setProductsOrdered(requestDto.getProductsOrdered());
        order.setTotalAmount(requestDto.getTotalAmount());
        order.setCurrency(requestDto.getCurrency());
        order.setStatus(requestDto.getStatus());
        order.setDeliveryNotes(requestDto.getDeliveryNotes());

        if (requestDto.getLineItems() != null) {
            order.replaceLineItems(requestDto.getLineItems()
                    .stream()
                    .map(this::mapToLineItem)
                    .toList());
        }

        if (previousStatus != requestDto.getStatus()) {
            order.recordStatus(requestDto.getStatus(), "Order updated by admin.");
        }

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
                mapStatusHistory(order),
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

    private Customer getCustomerByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));
    }

    private OrderResponseDto createOrderFromQuotation(Quotation quotation) {
        if (quotation.getStatus() != QuotationStatus.SENT) {
            throw new BadRequestException("Only sent quotations can be confirmed");
        }

        quotation.setStatus(QuotationStatus.ACCEPTED);
        quotationRepository.save(quotation);

        CustomerOrder order = new CustomerOrder(
                quotation.getCustomerId(),
                quotation.getId(),
                buildOrderNumber(quotation),
                quotation.getProductsQuoted(),
                quotation.getTotalAmount(),
                quotation.getCurrency(),
                OrderStatus.CONFIRMED,
                "Customer confirmed quotation " + quotation.getQuotationNumber() + ".");

        quotation.getLineItems()
                .stream()
                .map(this::mapQuotationLineItemToOrderLineItem)
                .forEach(order::addLineItem);

        order.recordStatus(OrderStatus.CONFIRMED, "Customer confirmed quotation " + quotation.getQuotationNumber() + ".");

        CustomerOrder savedOrder = customerOrderRepository.save(order);

        return mapToResponseDto(savedOrder);
    }

    private OrderLineItem mapQuotationLineItemToOrderLineItem(QuotationLineItem lineItem) {
        return new OrderLineItem(
                lineItem.getProductName(),
                lineItem.getColor(),
                lineItem.getSize(),
                lineItem.getQuantity(),
                lineItem.getUnitPrice(),
                lineItem.getLineTotal());
    }

    private String buildOrderNumber(Quotation quotation) {
        String quotationNumber = quotation.getQuotationNumber();

        if (quotationNumber != null && quotationNumber.startsWith("QT-")) {
            return quotationNumber.replaceFirst("QT-", "ORD-");
        }

        return "ORD-Q-" + quotation.getId();
    }

    private List<OrderStatusHistoryResponseDto> mapStatusHistory(CustomerOrder order) {
        if (order.getStatusHistory().isEmpty()) {
            return List.of(new OrderStatusHistoryResponseDto(
                    null,
                    order.getStatus(),
                    "Order created.",
                    order.getCreatedAt()));
        }

        return order.getStatusHistory()
                .stream()
                .map(this::mapToStatusHistoryResponseDto)
                .toList();
    }

    private OrderStatusHistoryResponseDto mapToStatusHistoryResponseDto(OrderStatusHistory history) {
        return new OrderStatusHistoryResponseDto(
                history.getId(),
                history.getStatus(),
                history.getNote(),
                history.getCreatedAt());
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
