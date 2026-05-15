package com.ffat.eticaret.product.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {

  @NotNull(message="Məhsul ID boş ola bilməz")
  private Long productId;

  @NotNull
  @Min(value = 1, message = "Miqdar minimum 1 olmalıdır")
  private Integer quantity;
}
