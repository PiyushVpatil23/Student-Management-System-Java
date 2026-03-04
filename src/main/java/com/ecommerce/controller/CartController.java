package com.ecommerce.controller;

import com.ecommerce.dto.AddToCartRequest;
import com.ecommerce.entity.CartItem;
import com.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    public ResponseEntity<CartItem> add(@Valid @RequestBody AddToCartRequest request) { return ResponseEntity.ok(cartService.addToCart(request)); }

    @GetMapping
    public ResponseEntity<List<CartItem>> list() { return ResponseEntity.ok(cartService.getCurrentUserCart()); }

    @DeleteMapping
    public ResponseEntity<Void> clear() {
        cartService.clearCurrentUserCart();
        return ResponseEntity.noContent().build();
    }
}
