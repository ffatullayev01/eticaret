package com.ffat.eticaret.product.service;

import com.ffat.eticaret.product.dto.request.OrderItemRequest;
import com.ffat.eticaret.product.dto.response.OrderItemResponse;
import com.ffat.eticaret.product.dto.request.OrderRequest;
import com.ffat.eticaret.product.dto.response.OrderResponse;
import com.ffat.eticaret.product.entity.Order;
import com.ffat.eticaret.product.entity.OrderItem;
import com.ffat.eticaret.product.entity.OrderStatus;
import com.ffat.eticaret.product.entity.Product;
import com.ffat.eticaret.product.entity.User;
import com.ffat.eticaret.product.exception.ResourceNotFoundException;
import com.ffat.eticaret.product.repository.OrderRepository;
import com.ffat.eticaret.product.repository.ProductRepository;
import com.ffat.eticaret.product.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

  private final UserRepository userRepository;
  private final ProductRepository productRepository;
  private final OrderRepository orderRepository;

  public OrderResponse createOrder(OrderRequest request, String email) {

    User user = userRepository.findByEmail(email)
        .orElseThrow(()-> new ResourceNotFoundException("Istifadeci tapilmadi"));

    Order order = Order.builder()
        .user(user)
        .status(OrderStatus.PENDING)
        .items(new ArrayList<>())
        .build();

    BigDecimal totalPrice = BigDecimal.ZERO;

    for (OrderItemRequest itemRequest : request.getItems()) {

      Product product = productRepository.findById(itemRequest.getProductId())
          .orElseThrow(()-> new ResourceNotFoundException(
              "Product tapilmadi" + itemRequest.getProductId()));

      if (product.getStock() < itemRequest.getQuantity()) {
        throw new ResourceNotFoundException(
                product.getName() + " Mehsulundan yalniz" +
                product.getStock() + "eded movcuddur");
      }

      OrderItem orderItem = OrderItem.builder()
          .order(order)
          .product(product)
          .quantity(itemRequest.getQuantity())
          .unitPrice(product.getPrice())
          .build();

      order.getItems().add(orderItem);

      product.setStock(product.getStock() - itemRequest.getQuantity());
      productRepository.save(product);

      BigDecimal subtotal = product.getPrice()
          .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
      totalPrice = totalPrice.add(subtotal);
    }

    order.setTotalPrice(totalPrice);
    Order savedOrder = orderRepository.save(order);

    return toResponse(savedOrder);
  }

  public List<OrderResponse> getMyOrders(String email) {
    return orderRepository.findByUserEmailOrderByCreatedAtDesc(email)
        .stream()
        .map(this::toResponse)
        .toList();
  }

  public OrderResponse getOrderById(Long id, String email) {
    Order order = orderRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Sifariş tapılmadı: " + id));

    if (!order.getUser().getEmail().equals(email)) {
      throw new RuntimeException("Bu sifarişə baxmaq icazəniz yoxdur");
    }

    return toResponse(order);
  }

  public OrderResponse cancelOrder(Long id, String email) {
    Order order = orderRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Sifariş tapılmadı: " + id));

    if (!order.getUser().getEmail().equals(email)) {
      throw new RuntimeException("Bu sifarişi ləğv etmək icazəniz yoxdur");
    }

    if (!order.getStatus().equals(OrderStatus.PENDING)) {
      throw new RuntimeException("Yalnız gözləmədəki sifarişi ləğv etmək olar");
    }

    for (OrderItem item : order.getItems()) {
      Product product = item.getProduct();
      product.setStock(product.getStock() + item.getQuantity());
      productRepository.save(product);
    }

    order.setStatus(OrderStatus.CANCELLED);
    return toResponse(orderRepository.save(order));
  }

  private OrderResponse toResponse(Order order) {
    List<OrderItemResponse> itemResponses = order.getItems().stream()
        .map(item -> OrderItemResponse.builder()
            .productId(item.getProduct().getId())
            .productName(item.getProduct().getName())
            .quantity(item.getQuantity())
            .unitPrice(item.getUnitPrice())
            .subtotal(item.getUnitPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity())))
            .build())
        .toList();

    return OrderResponse.builder()
        .id(order.getId())
        .userEmail(order.getUser().getEmail())
        .items(itemResponses)
        .status(order.getStatus())
        .totalPrice(order.getTotalPrice())
        .createdAt(order.getCreatedAt())
        .build();
  }
}
