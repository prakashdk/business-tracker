package com.hobbysaas.scp.scp_product.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hobbysaas.scp.scp_product.entities.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    /**
     * Find product by code
     */
    Optional<Product> findByCode(String code);

    /**
     * Check if code exists
     */
    boolean existsByCode(String code);

    /**
     * Find products by status
     */
    Page<Product> findByStatus(Product.Status status, Pageable pageable);

    /**
     * Get all active products
     */
    Page<Product> findByStatusOrderByNameAsc(Product.Status status, Pageable pageable);

    /**
     * Search products by name (case-insensitive)
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Product> searchByName(@Param("name") String name, Pageable pageable);

    /**
     * Search products by code (case-insensitive)
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.code) LIKE LOWER(CONCAT('%', :code, '%'))")
    Page<Product> searchByCode(@Param("code") String code, Pageable pageable);

    /**
     * Search products by name and status
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "AND p.status = :status")
    Page<Product> searchByNameAndStatus(@Param("name") String name,
                                        @Param("status") Product.Status status,
                                        Pageable pageable);

    /**
     * Search products by description
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.description) LIKE LOWER(CONCAT('%', :description, '%'))")
    Page<Product> searchByDescription(@Param("description") String description, Pageable pageable);

    /**
     * Get all products with pagination and sorting
     */
    Page<Product> findAllByOrderByNameAsc(Pageable pageable);

    /**
     * Get all active products in alphabetical order
     */
    List<Product> findByStatusOrderByNameAsc(Product.Status status);

    /**
     * Count products by status
     */
    long countByStatus(Product.Status status);

    /**
     * Count active products
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.status = 'ACTIVE'")
    long countActiveProducts();

    /**
     * Check if code exists (case-insensitive)
     */
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Product p WHERE LOWER(p.code) = LOWER(:code)")
    boolean existsByCodeIgnoreCase(@Param("code") String code);

    /**
     * Find product by code (case-insensitive)
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.code) = LOWER(:code)")
    Optional<Product> findByCodeIgnoreCase(@Param("code") String code);
}
