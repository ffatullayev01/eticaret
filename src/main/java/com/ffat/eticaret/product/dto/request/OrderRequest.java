package com.ffat.eticaret.product.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

  @NotEmpty(message = "Məhsul boş ola bilməz")
  private List<OrderItemRequest> items;
}
