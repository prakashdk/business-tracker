package com.hobbysaas.scp.scp_product.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hobbysaas.scp.scp_product.entities.Product;
import com.hobbysaas.scp.scp_product.repositories.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Create a new product
     */
    public Product createProduct(String code, String name, String description, String image, Product.Status status) {
        validateProductInput(code, name, status);

        if (productRepository.existsByCode(code)) {
            throw new IllegalArgumentException("Product code already exists: " + code);
        }

        Product product = Product.builder()
                .code(code.trim())
                .name(name.trim())
                .description(description != null ? description.trim() : null)
                .image(image)
                .status(status)
                .build();

        Product saved = productRepository.save(product);
        log.info("Product created: {} with code {}", saved.getId(), saved.getCode());
        return saved;
    }

    /**
     * Get product by ID
     */
    @Transactional(readOnly = true)
    public Product getProductById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    /**
     * Get product by code
     */
    @Transactional(readOnly = true)
    public Product getProductByCode(String code) {
        validateCode(code);
        return productRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Product not found for code: " + code));
    }

    /**
     * Get all products with pagination
     */
    @Transactional(readOnly = true)
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAllByOrderByNameAsc(pageable);
    }

    /**
     * Update product
     */
    public Product updateProduct(UUID id, String name, String description, String image, Product.Status status) {
        Product product = getProductById(id);

        if (name != null && !name.isBlank()) {
            product.setName(name.trim());
        }

        if (description != null && !description.isBlank()) {
            product.setDescription(description.trim());
        }

        if (image != null) {
            product.setImage(image);
        }

        if (status != null) {
            product.setStatus(status);
        }

        Product updated = productRepository.save(product);
        log.info("Product updated: {}", id);
        return updated;
    }

    /**
     * Delete product by ID
     */
    public void deleteProduct(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found: " + id);
        }
        productRepository.deleteById(id);
        log.info("Product deleted: {}", id);
    }

    /**
     * Validate product input
     */
    private void validateProductInput(String code, String name, Product.Status status) {
        validateCode(code);
        validateName(name);
        validateStatus(status);
    }

    /**
     * Validate product code
     */
    private void validateCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Product code cannot be empty");
        }
        if (code.length() < 2) {
            throw new IllegalArgumentException("Product code must be at least 2 characters");
        }
        if (code.length() > 100) {
            throw new IllegalArgumentException("Product code is too long (max 100 characters)");
        }
    }

    /**
     * Validate product name
     */
    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        if (name.length() < 2) {
            throw new IllegalArgumentException("Product name must be at least 2 characters");
        }
        if (name.length() > 255) {
            throw new IllegalArgumentException("Product name is too long (max 255 characters)");
        }
    }

    /**
     * Validate product status
     */
    private void validateStatus(Product.Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Product status cannot be null");
        }
    }
}
