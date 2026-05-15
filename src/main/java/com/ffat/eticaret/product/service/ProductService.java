package com.ffat.eticaret.product.service;

import com.ffat.eticaret.product.dto.request.ProductRequest;
import com.ffat.eticaret.product.dto.request.ProductVariantRequest;
import com.ffat.eticaret.product.dto.response.ProductResponse;
import com.ffat.eticaret.product.dto.response.ProductVariantResponse;
import com.ffat.eticaret.product.entity.Product;
import com.ffat.eticaret.product.entity.ProductType;
import com.ffat.eticaret.product.entity.ProductVariant;
import com.ffat.eticaret.product.exception.DuplicateResourceException;
import com.ffat.eticaret.product.exception.ResourceNotFoundException;
import com.ffat.eticaret.product.repository.OrderItemRepository;
import com.ffat.eticaret.product.repository.ProductRepository;
import com.ffat.eticaret.product.repository.ProductVariantRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

  private final ProductRepository productRepository;
  private final OrderItemRepository orderItemRepository;
  private final ProductVariantRepository productVariantRepository;


  public Page<ProductResponse> getAllProducts(int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    return productRepository.findByActiveTrue(pageable)
        .map(this::toResponse);
  }

  public ProductResponse getProductById(Long id) {
    Product product = productRepository.findById(id)
        .orElseThrow(()->new RuntimeException("Məhsul tapılmadı: " + id));
    return toResponse(product);
  }

  public Page<ProductResponse> getProductsByCategory(String category, int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    return productRepository.findByCategoryAndActiveTrue(category, pageable)
        .map(this::toResponse);
  }

  public Page<ProductResponse> searchProducts(String name, int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    return productRepository.findByNameContainingIgnoreCaseAndActiveTrue(name, pageable)
        .map(this::toResponse);
  }

  public ProductResponse createProduct(ProductRequest request) {
    if (productRepository.existsByNameIgnoreCase(request.getName())){
      throw new DuplicateResourceException("Bu adda məhsul artıq mövcuddur");
    }

    Product product = Product.builder()
        .name(request.getName())
        .description(request.getDescription())
        .price(request.getPrice())
        .stock(request.getStock())
        .imageUrl(request.getImageUrl())
        .category(request.getCategory())
        .productType(request.getProductType() != null ? request.getProductType() : ProductType.READY)
        .active(request.getActive() != null ? request.getActive() : true)
        .build();

    Product saved = productRepository.save(product);

    if (request.getVariants()!= null && !request.getVariants().isEmpty()){
      for (ProductVariantRequest v : request.getVariants()){
        ProductVariant variant = ProductVariant.builder()
            .product(saved)
            .size(v.getSize())
            .price(v.getPrice())
            .stock(v.getStock())
            .build();
        productVariantRepository.save(variant);
      }
    }

    return toResponse(saved);
  }

  @Transactional
  public ProductResponse toggleActive(Long id) {
    Product product = productRepository.findById(id)
        .orElseThrow(()->new ResourceNotFoundException("Məhsul tapılmadı: " +id));
    product.setActive(!product.isActive());
    return toResponse(productRepository.save(product));
  }

  public ProductResponse updateProduct(Long id, ProductRequest request) {
    Product product  = productRepository.findById(id)
        .orElseThrow(()-> new RuntimeException("Məhsul tapılmadı: " + id));

    product.setName(request.getName());
    product.setDescription(request.getDescription());
    product.setPrice(request.getPrice());
    product.setStock(request.getStock());
    product.setImageUrl(request.getImageUrl());
    product.setCategory(request.getCategory());
    product.setProductType(request.getProductType() != null ? request.getProductType() : product.getProductType());
    product.setActive(request.getActive() != null ? request.getActive() : product.isActive());

    if (request.getVariants() != null) {
      productVariantRepository.deleteByProductId(id);

      for (ProductVariantRequest v : request.getVariants()){
        ProductVariant variant = ProductVariant.builder()
            .product(product)
            .size(v.getSize())
            .price(v.getPrice())
            .stock(v.getStock())
            .build();
        productVariantRepository.save(variant);
      }
    }

    return toResponse(productRepository.save(product));
  }

  @Transactional
  public void deleteProduct(Long id) {
    Product product = productRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Məhsul tapılmadı: " + id));

    orderItemRepository.deleteByProductId(id);
    productRepository.delete(product);
  }

  private ProductResponse toResponse(Product product) {

    List<ProductVariantResponse> variants = productVariantRepository
        .findByProductId(product.getId())
        .stream()
        .map(v -> ProductVariantResponse.builder()
            .id(v.getId())
            .size(v.getSize())
            .price(v.getPrice())
            .stock(v.getStock())
            .build())
        .collect(Collectors.toList());

    return ProductResponse.builder()
        .id(product.getId())
        .name(product.getName())
        .description(product.getDescription())
        .price(product.getPrice())
        .stock(product.getStock())
        .imageUrl(product.getImageUrl())
        .category(product.getCategory())
        .productType(product.getProductType())
        .active(product.isActive())
        .createdAt(product.getCreatedAt())
        .variants(variants)
        .build();
  }
}