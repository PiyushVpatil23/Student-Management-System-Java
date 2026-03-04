package com.ecommerce.service;

import com.ecommerce.dto.AddToCartRequest;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.repository.CartItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductService productService;
    private final CurrentUserService currentUserService;

    public CartService(CartItemRepository cartItemRepository, ProductService productService, CurrentUserService currentUserService) {
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
        this.currentUserService = currentUserService;
    }

    public CartItem addToCart(AddToCartRequest request) {
        User user = currentUserService.getCurrentUser();
        Product product = productService.getById(request.getProductId());
        if (product.getStock() < request.getQuantity()) throw new BadRequestException("Insufficient stock available.");

        CartItem item = cartItemRepository.findByUserAndProduct(user, product).orElseGet(CartItem::new);
        item.setUser(user); item.setProduct(product);
        item.setQuantity((item.getQuantity() == null ? 0 : item.getQuantity()) + request.getQuantity());
        return cartItemRepository.save(item);
    }

    public List<CartItem> getCurrentUserCart() { return cartItemRepository.findByUser(currentUserService.getCurrentUser()); }

    public void clearCurrentUserCart() { cartItemRepository.deleteByUser(currentUserService.getCurrentUser()); }
}
