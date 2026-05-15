package com.ffat.eticaret.product.repository;

import com.ffat.eticaret.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

  Page<Product> findByNameContainingIgnoreCaseAndActiveTrue(String search, Pageable pageable);

  Page<Product> findByCategoryAndActiveTrue(String category, Pageable pageable);

  List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

  boolean existsByNameIgnoreCase(String name);

  Page<Product> findByActiveTrue(Pageable pageable);

}
