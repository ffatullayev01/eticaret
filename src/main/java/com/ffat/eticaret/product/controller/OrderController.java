package com.ffat.eticaret.product.controller;

import com.ffat.eticaret.product.dto.request.OrderRequest;
import com.ffat.eticaret.product.dto.response.OrderResponse;
import com.ffat.eticaret.product.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

  private final OrderService orderService;

  @PostMapping
  public ResponseEntity<OrderResponse> createOrder(
      @RequestBody @Valid OrderRequest request,
      Authentication authentication) {
    String email = authentication.getName();
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(orderService.createOrder(request, email));
  }

  @GetMapping
  public ResponseEntity<List<OrderResponse>> getMyOrders(Authentication authentication) {
    String email = authentication.getName();
    return ResponseEntity.ok(orderService.getMyOrders(email));
  }

  @GetMapping("/{id}")
  public ResponseEntity<OrderResponse> getOrderById(
      @PathVariable Long id,
      Authentication authentication) {
    String email = authentication.getName();
    return ResponseEntity.ok(orderService.getOrderById(id, email));
  }

  @PatchMapping("/{id}/cancel")
  public ResponseEntity<OrderResponse> cancelOrder(
      @PathVariable Long id,
      Authentication authentication) {
    String email = authentication.getName();
    return ResponseEntity.ok(orderService.cancelOrder(id, email));
  }
}
