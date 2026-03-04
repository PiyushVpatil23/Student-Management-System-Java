package com.ecommerce.service;

import com.ecommerce.dto.ProductRequest;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.ProductRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) { this.productRepository = productRepository; }

    public Product create(ProductRequest request) {
        Product p = new Product();
        p.setName(request.getName()); p.setDescription(request.getDescription()); p.setPrice(request.getPrice()); p.setStock(request.getStock());
        return productRepository.save(p);
    }

    public Page<Product> getAll(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return productRepository.findAll(pageable);
    }

    public Product update(Long id, ProductRequest request) {
        Product product = getById(id);
        product.setName(request.getName()); product.setDescription(request.getDescription()); product.setPrice(request.getPrice()); product.setStock(request.getStock());
        return productRepository.save(product);
    }

    public void delete(Long id) { productRepository.delete(getById(id)); }

    public Product getById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }
}
