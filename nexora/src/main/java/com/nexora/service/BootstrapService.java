package com.nexora.service;

import com.nexora.entity.AppUser;
import com.nexora.enums.RoleName;
import com.nexora.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapService implements ApplicationRunner {

  private final UserRepository users;
  private final PasswordEncoder encoder;

  @Value("${app.bootstrap-admin.email}")
  String email;

  @Value("${app.bootstrap-admin.password}")
  String password;

  public BootstrapService(UserRepository u, PasswordEncoder e) {
    users = u;
    encoder = e;
  }

  public void run(ApplicationArguments args) {
    if (password.isBlank()) return;
    if (
      password.length() < 12 ||
      password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
    ) throw new IllegalStateException("Check bootstrap password length");
    if (!users.existsByEmailIgnoreCase(email)) users.save(
      new AppUser(
        "NEXORA Administrator",
        email,
        encoder.encode(password),
        RoleName.ADMIN
      )
    );
  }
}
