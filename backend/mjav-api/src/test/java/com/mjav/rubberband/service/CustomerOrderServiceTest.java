package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateOrderRequestDto;
import com.mjav.rubberband.dto.CreateOrderLineItemDto;
import com.mjav.rubberband.dto.OrderResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.OrderLineItem;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.QuotationLineItem;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerOrderServiceTest {

    @Mock
    private CustomerOrderRepository customerOrderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private QuotationRepository quotationRepository;

    private CustomerOrderService customerOrderService;

    @BeforeEach
    void setUp() {
        customerOrderService = new CustomerOrderService(
                customerOrderRepository,
                userRepository,
                customerRepository,
                quotationRepository);
    }

    @Test
    void getCurrentCustomerOrdersReturnsOnlyLoggedInCustomerOrders() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        CustomerOrder firstOrder = new CustomerOrder(
                25L,
                100L,
                "ORD-2026-001",
                "Natural Rubber Band - 3 tons",
                new BigDecimal("1250.00"),
                "CAD",
                OrderStatus.CONFIRMED,
                "Deliver to Toronto warehouse.");

        CustomerOrder secondOrder = new CustomerOrder(
                25L,
                101L,
                "ORD-2026-002",
                "Red Rubber Band - 1 ton",
                new BigDecimal("950.00"),
                "CAD",
                OrderStatus.PROCESSING,
                "Second customer order.");

        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 11, 12, 20);

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(firstOrder, "id", 200L);
        ReflectionTestUtils.setField(firstOrder, "createdAt", createdAt);
        ReflectionTestUtils.setField(secondOrder, "id", 201L);
        ReflectionTestUtils.setField(secondOrder, "createdAt", createdAt.minusDays(1));

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(customerOrderRepository.findByCustomerIdOrderByCreatedAtDesc(25L))
                .thenReturn(List.of(firstOrder, secondOrder));

        List<OrderResponseDto> orders =
                customerOrderService.getCurrentCustomerOrders("raj@maplepackaging.ca");

        assertEquals(2, orders.size());
        assertTrue(orders.stream()
                .allMatch(order -> order.getCustomerId().equals(25L)));

        OrderResponseDto response = orders.get(0);

        assertEquals(200L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals(100L, response.getQuotationId());
        assertEquals("ORD-2026-001", response.getOrderNumber());
        assertEquals("Natural Rubber Band - 3 tons", response.getProductsOrdered());
        assertEquals(new BigDecimal("1250.00"), response.getTotalAmount());
        assertEquals("CAD", response.getCurrency());
        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        assertEquals("Deliver to Toronto warehouse.", response.getDeliveryNotes());
        assertEquals(createdAt, response.getCreatedAt());

        verify(customerOrderRepository).findByCustomerIdOrderByCreatedAtDesc(25L);
        verify(customerOrderRepository, never()).findAll();
    }

    @Test
    void createOrderForAdminSavesOrderFromQuotation() {
        Customer customer = new Customer(
                new User("Raj Kumar", "raj@maplepackaging.ca", "encoded-password", UserRole.CUSTOMER),
                "Maple Packaging Ltd",
                "Wholesaler");

        Quotation quotation = new Quotation(
                25L,
                10L,
                "QT-2026-002",
                "Natural Rubber Band - 5 tons",
                new BigDecimal("2100.00"),
                "CAD",
                QuotationStatus.ACCEPTED,
                "Customer approved quotation.");

        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();

        ReflectionTestUtils.setField(requestDto, "customerId", 25L);
        ReflectionTestUtils.setField(requestDto, "quotationId", 101L);
        ReflectionTestUtils.setField(requestDto, "orderNumber", "ORD-2026-002");
        ReflectionTestUtils.setField(requestDto, "productsOrdered", "Natural Rubber Band - 5 tons");
        ReflectionTestUtils.setField(requestDto, "totalAmount", new BigDecimal("2100.00"));
        ReflectionTestUtils.setField(requestDto, "currency", "CAD");
        ReflectionTestUtils.setField(requestDto, "status", OrderStatus.CONFIRMED);
        ReflectionTestUtils.setField(requestDto, "deliveryNotes", "Deliver to Toronto warehouse.");
        ReflectionTestUtils.setField(requestDto, "lineItems", List.of(createLineItemDto()));

        when(customerRepository.findById(25L)).thenReturn(Optional.of(customer));
        when(quotationRepository.findById(101L)).thenReturn(Optional.of(quotation));
        when(customerOrderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> {
                    CustomerOrder savedOrder = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedOrder, "id", 201L);
                    return savedOrder;
                });

        OrderResponseDto response = customerOrderService.createOrderForAdmin(requestDto);

        ArgumentCaptor<CustomerOrder> orderCaptor = ArgumentCaptor.forClass(CustomerOrder.class);
        verify(customerOrderRepository).save(orderCaptor.capture());

        CustomerOrder savedOrder = orderCaptor.getValue();

        assertEquals(25L, savedOrder.getCustomerId());
        assertEquals(101L, savedOrder.getQuotationId());
        assertEquals("ORD-2026-002", savedOrder.getOrderNumber());
        assertEquals("Natural Rubber Band - 5 tons", savedOrder.getProductsOrdered());
        assertEquals(new BigDecimal("2100.00"), savedOrder.getTotalAmount());
        assertEquals("CAD", savedOrder.getCurrency());
        assertEquals(OrderStatus.CONFIRMED, savedOrder.getStatus());
        assertEquals("Deliver to Toronto warehouse.", savedOrder.getDeliveryNotes());
        assertEquals(1, savedOrder.getLineItems().size());
        assertEquals("Natural Rubber Band", savedOrder.getLineItems().get(0).getProductName());
        assertEquals(new BigDecimal("350.00"), savedOrder.getLineItems().get(0).getUnitPrice());
        assertEquals(new BigDecimal("2100.00"), savedOrder.getLineItems().get(0).getLineTotal());
        assertEquals(1, savedOrder.getStatusHistory().size());
        assertEquals(OrderStatus.CONFIRMED, savedOrder.getStatusHistory().get(0).getStatus());

        assertEquals(201L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals(101L, response.getQuotationId());
        assertEquals("ORD-2026-002", response.getOrderNumber());
        assertEquals(1, response.getLineItems().size());
        assertEquals("Natural Rubber Band", response.getLineItems().get(0).getProductName());
        assertEquals(1, response.getStatusHistory().size());
        assertEquals(OrderStatus.CONFIRMED, response.getStatusHistory().get(0).getStatus());
    }

    @Test
    void confirmQuotationForCurrentCustomerCreatesOrderFromQuotation() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        Quotation quotation = new Quotation(
                25L,
                10L,
                "QT-2026-005",
                "Natural Rubber Band - 5 tons",
                new BigDecimal("2100.00"),
                "CAD",
                QuotationStatus.SENT,
                "Valid for 15 days.");

        quotation.addLineItem(new QuotationLineItem(
                "Natural Rubber Band",
                "Natural",
                "Large",
                "5 tons",
                new BigDecimal("350.00"),
                new BigDecimal("2100.00")));

        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(quotation, "id", 105L);

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(quotationRepository.findById(105L)).thenReturn(Optional.of(quotation));
        when(customerOrderRepository.findByQuotationId(105L)).thenReturn(Optional.empty());
        when(customerOrderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> {
                    CustomerOrder savedOrder = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedOrder, "id", 205L);
                    return savedOrder;
                });

        OrderResponseDto response = customerOrderService.confirmQuotationForCurrentCustomer(
                105L,
                "raj@maplepackaging.ca");

        ArgumentCaptor<CustomerOrder> orderCaptor = ArgumentCaptor.forClass(CustomerOrder.class);
        verify(customerOrderRepository).save(orderCaptor.capture());
        verify(quotationRepository).save(quotation);

        CustomerOrder savedOrder = orderCaptor.getValue();

        assertEquals(QuotationStatus.ACCEPTED, quotation.getStatus());
        assertEquals(25L, savedOrder.getCustomerId());
        assertEquals(105L, savedOrder.getQuotationId());
        assertEquals("ORD-2026-005", savedOrder.getOrderNumber());
        assertEquals(OrderStatus.CONFIRMED, savedOrder.getStatus());
        assertEquals(1, savedOrder.getLineItems().size());
        assertEquals("Natural Rubber Band", savedOrder.getLineItems().get(0).getProductName());

        assertEquals(205L, response.getId());
        assertEquals("ORD-2026-005", response.getOrderNumber());
        assertEquals(1, response.getLineItems().size());
        assertEquals(1, response.getStatusHistory().size());
        assertEquals(OrderStatus.CONFIRMED, response.getStatusHistory().get(0).getStatus());
    }

    @Test
    void updateOrderStatusForAdminAppendsTimelineEntry() {
        CustomerOrder order = new CustomerOrder(
                25L,
                101L,
                "ORD-2026-002",
                "Natural Rubber Band - 5 tons",
                new BigDecimal("2100.00"),
                "CAD",
                OrderStatus.CONFIRMED,
                "Deliver to Toronto warehouse.");

        ReflectionTestUtils.setField(order, "id", 201L);

        when(customerOrderRepository.findById(201L)).thenReturn(Optional.of(order));
        when(customerOrderRepository.save(order)).thenReturn(order);

        OrderResponseDto response = customerOrderService.updateOrderStatusForAdmin(
                201L,
                OrderStatus.PROCESSING);

        assertEquals(OrderStatus.PROCESSING, response.getStatus());
        assertEquals(1, response.getStatusHistory().size());
        assertEquals(OrderStatus.PROCESSING, response.getStatusHistory().get(0).getStatus());
        assertEquals("Order status updated by admin.", response.getStatusHistory().get(0).getNote());

        verify(customerOrderRepository).save(order);
    }

    @Test
    void updateOrderForAdminUpdatesFieldsAndReplacesLineItems() {
        Customer customer = new Customer(
                new User("Raj Kumar", "raj@maplepackaging.ca", "encoded-password", UserRole.CUSTOMER),
                "Maple Packaging Ltd",
                "Wholesaler");

        Quotation quotation = new Quotation(
                25L,
                10L,
                "QT-2026-009",
                "Natural Rubber Band - 4 tons",
                new BigDecimal("1800.00"),
                "CAD",
                QuotationStatus.ACCEPTED,
                "Accepted quotation.");

        CustomerOrder order = new CustomerOrder(
                25L,
                109L,
                "ORD-2026-009",
                "Natural Rubber Band - 4 tons",
                new BigDecimal("1800.00"),
                "CAD",
                OrderStatus.CONFIRMED,
                "Original delivery notes.");

        order.addLineItem(new OrderLineItem(
                "Natural Rubber Band",
                "Natural",
                "Large",
                "4 tons",
                new BigDecimal("450.00"),
                new BigDecimal("1800.00")));

        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();

        ReflectionTestUtils.setField(order, "id", 209L);
        ReflectionTestUtils.setField(quotation, "id", 109L);
        ReflectionTestUtils.setField(requestDto, "customerId", 25L);
        ReflectionTestUtils.setField(requestDto, "quotationId", 109L);
        ReflectionTestUtils.setField(requestDto, "orderNumber", "ORD-2026-009-REV");
        ReflectionTestUtils.setField(requestDto, "productsOrdered", "Red Rubber Band - 6 tons");
        ReflectionTestUtils.setField(requestDto, "totalAmount", new BigDecimal("2700.00"));
        ReflectionTestUtils.setField(requestDto, "currency", "CAD");
        ReflectionTestUtils.setField(requestDto, "status", OrderStatus.PROCESSING);
        ReflectionTestUtils.setField(requestDto, "deliveryNotes", "Updated delivery notes.");
        ReflectionTestUtils.setField(requestDto, "lineItems", List.of(createUpdatedLineItemDto()));

        when(customerRepository.findById(25L)).thenReturn(Optional.of(customer));
        when(quotationRepository.findById(109L)).thenReturn(Optional.of(quotation));
        when(customerOrderRepository.findById(209L)).thenReturn(Optional.of(order));
        when(customerOrderRepository.save(order)).thenReturn(order);

        OrderResponseDto response = customerOrderService.updateOrderForAdmin(209L, requestDto);

        assertEquals("ORD-2026-009-REV", response.getOrderNumber());
        assertEquals("Red Rubber Band - 6 tons", response.getProductsOrdered());
        assertEquals(new BigDecimal("2700.00"), response.getTotalAmount());
        assertEquals(OrderStatus.PROCESSING, response.getStatus());
        assertEquals("Updated delivery notes.", response.getDeliveryNotes());
        assertEquals(1, response.getLineItems().size());
        assertEquals("Red Rubber Band", response.getLineItems().get(0).getProductName());
        assertEquals(new BigDecimal("2700.00"), response.getLineItems().get(0).getLineTotal());
        assertEquals(1, response.getStatusHistory().size());
        assertEquals(OrderStatus.PROCESSING, response.getStatusHistory().get(0).getStatus());
        assertEquals("Order updated by admin.", response.getStatusHistory().get(0).getNote());

        verify(customerOrderRepository).save(order);
    }

    private CreateOrderLineItemDto createLineItemDto() {
        CreateOrderLineItemDto lineItemDto = new CreateOrderLineItemDto();

        ReflectionTestUtils.setField(lineItemDto, "productName", "Natural Rubber Band");
        ReflectionTestUtils.setField(lineItemDto, "color", "Natural");
        ReflectionTestUtils.setField(lineItemDto, "size", "Large");
        ReflectionTestUtils.setField(lineItemDto, "quantity", "5 tons");
        ReflectionTestUtils.setField(lineItemDto, "unitPrice", new BigDecimal("350.00"));
        ReflectionTestUtils.setField(lineItemDto, "lineTotal", new BigDecimal("2100.00"));

        return lineItemDto;
    }

    private CreateOrderLineItemDto createUpdatedLineItemDto() {
        CreateOrderLineItemDto lineItemDto = new CreateOrderLineItemDto();

        ReflectionTestUtils.setField(lineItemDto, "productName", "Red Rubber Band");
        ReflectionTestUtils.setField(lineItemDto, "color", "Red");
        ReflectionTestUtils.setField(lineItemDto, "size", "Large");
        ReflectionTestUtils.setField(lineItemDto, "quantity", "6 tons");
        ReflectionTestUtils.setField(lineItemDto, "unitPrice", new BigDecimal("450.00"));
        ReflectionTestUtils.setField(lineItemDto, "lineTotal", new BigDecimal("2700.00"));

        return lineItemDto;
    }
}
