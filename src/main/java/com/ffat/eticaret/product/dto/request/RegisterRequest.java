package com.ffat.eticaret.product.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

  @NotBlank(message = "Ad boş ola bilməz")
  private String fullName;

  @NotBlank(message = "Email boş ola bilməz")
  @Email(message = "Email düzgün formatda deyil")
  private String email;

  @NotBlank(message = "Şifrə boş ola bilməz")
  @Size(min = 6, message = "Şifrə minimum 6 simvol olmalıdır")
  private String password;
}
