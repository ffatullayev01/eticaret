package com.ffat.eticaret.product.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductVariantRequest {

  private String size;
  private BigDecimal price;
  private Integer stock;

}
