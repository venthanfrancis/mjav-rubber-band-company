package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.CreateOrderRequestDto;
import com.mjav.rubberband.dto.OrderResponseDto;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.service.CustomerOrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final CustomerOrderService customerOrderService;

    public AdminOrderController(CustomerOrderService customerOrderService) {
        this.customerOrderService = customerOrderService;
    }

    @GetMapping
    public List<OrderResponseDto> getAllOrders() {
        return customerOrderService.getAllOrdersForAdmin();
    }

    @PostMapping
    public OrderResponseDto createOrder(
            @Valid @RequestBody CreateOrderRequestDto requestDto) {
        return customerOrderService.createOrderForAdmin(requestDto);
    }

    @GetMapping("/{orderId}")
    public OrderResponseDto getOrderById(@PathVariable Long orderId) {
        return customerOrderService.getOrderByIdForAdmin(orderId);
    }

    @PutMapping("/{orderId}")
    public OrderResponseDto updateOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody CreateOrderRequestDto requestDto) {
        return customerOrderService.updateOrderForAdmin(orderId, requestDto);
    }

    @PatchMapping("/{orderId}/status")
    public OrderResponseDto updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {
        return customerOrderService.updateOrderStatusForAdmin(orderId, status);
    }
}
