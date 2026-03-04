package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CustomerOrderRepository;
import com.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final CartItemRepository cartItemRepository;
    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;

    public OrderService(CartItemRepository cartItemRepository, CustomerOrderRepository orderRepository, ProductRepository productRepository, CurrentUserService currentUserService, NotificationService notificationService) {
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.currentUserService = currentUserService;
        this.notificationService = notificationService;
    }

    @Transactional
    public CustomerOrder placeOrder(String paymentMethod) {
        User user = currentUserService.getCurrentUser();
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        if (cartItems.isEmpty()) throw new BadRequestException("Cart is empty.");

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product.getStock() < cartItem.getQuantity()) throw new BadRequestException("Insufficient stock for product: " + product.getName());

            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));

            OrderItem item = new OrderItem();
            item.setProduct(product); item.setQuantity(cartItem.getQuantity()); item.setUnitPrice(product.getPrice());
            orderItems.add(item);
        }

        simulatePayment(total, paymentMethod);

        CustomerOrder order = new CustomerOrder();
        order.setUser(user); order.setCreatedAt(LocalDateTime.now()); order.setStatus("PLACED"); order.setTotalAmount(total);
        for (OrderItem item : orderItems) { item.setOrder(order); }
        order.setItems(orderItems);

        CustomerOrder saved = orderRepository.save(order);
        cartItemRepository.deleteByUser(user);
        notificationService.sendOrderConfirmation(user.getEmail(), saved);
        log.info("Order {} placed by {} using payment method {}", saved.getId(), user.getEmail(), paymentMethod);
        return saved;
    }

    public Page<CustomerOrder> myOrders(int page, int size) {
        return orderRepository.findByUser(currentUserService.getCurrentUser(), PageRequest.of(page, size));
    }

    private void simulatePayment(BigDecimal amount, String paymentMethod) {
        log.info("Simulating payment of {} through {}", amount, paymentMethod);
    }
}
