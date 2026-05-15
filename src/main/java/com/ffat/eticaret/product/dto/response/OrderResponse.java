package com.ffat.eticaret.product.dto.response;

import com.ffat.eticaret.product.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

  private Long id;
  private String userEmail;
  private List<OrderItemResponse> items;
  private OrderStatus status;
  private BigDecimal totalPrice;
  private LocalDateTime createdAt;
}
