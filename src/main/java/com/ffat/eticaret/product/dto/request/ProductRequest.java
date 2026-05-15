package com.ffat.eticaret.product.dto.request;

import com.ffat.eticaret.product.entity.ProductType;
import com.ffat.eticaret.product.entity.ProductVariant;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

  @NotBlank(message = "Ad boş ola bilməz")
  private String name;

  private String description;

  @NotNull(message = "Qiymət boş ola bilməz")
  @DecimalMin(value = "0.0", message = "Qiymət mənfi ola bilməz")
  private BigDecimal price;

  @NotNull(message = "Stok boş ola bilməz")
  @Min(value = 0, message = "Stok mənfi ola bilməz")
  private Integer stock;

  private String imageUrl;

  @NotBlank(message = "Kateqoriya boş ola bilməz")
  private String category;

  private Boolean active = true;

  private ProductType productType = ProductType.READY;

  private List<ProductVariantRequest> variants;

}
