package com.ffat.eticaret;

import com.ffat.eticaret.product.entity.Role;
import com.ffat.eticaret.product.entity.User;
import com.ffat.eticaret.product.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @Override
  public void run(ApplicationArguments args) {

    if (userRepository.existsByEmail("admin@eticaret.az")) {
      return;
    }
    User admin = User.builder()
        .fullName("Admin")
        .email("admin@eticaret.az")
        .password(passwordEncoder.encode("Admin@123"))
        .role(Role.ROLE_ADMIN)
        .build();

    userRepository.save(admin);

    System.out.println("✓ Admin yaradıldı: admin@eticaret.az / Admin@123");
  }


}
