package com.ecommerce.controller;

import com.ecommerce.entity.CustomerOrder;
import com.ecommerce.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) { this.orderService = orderService; }

    @PostMapping
    public ResponseEntity<CustomerOrder> placeOrder(@RequestBody Map<String, String> payload) {
        String paymentMethod = payload.getOrDefault("paymentMethod", "SIMULATED");
        return ResponseEntity.ok(orderService.placeOrder(paymentMethod));
    }

    @GetMapping("/my")
    public ResponseEntity<Page<CustomerOrder>> myOrders(@RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.myOrders(page, size));
    }
}
