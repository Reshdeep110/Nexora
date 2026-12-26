package com.nexora.service;

import com.nexora.dto.request.*;
import com.nexora.dto.response.*;
import com.nexora.entity.*;
import com.nexora.enums.RoleName;
import com.nexora.exception.BusinessExceptions;
import com.nexora.repository.*;
import com.nexora.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  private final UserRepository users;
  private final CustomerRepository customers;
  private final PasswordEncoder encoder;
  private final AuthenticationManager auth;
  private final JwtService jwt;

  public AuthService(
    UserRepository u,
    CustomerRepository c,
    PasswordEncoder e,
    AuthenticationManager a,
    JwtService j
  ) {
    users = u;
    customers = c;
    encoder = e;
    auth = a;
    jwt = j;
  }

  @Transactional
  public TokenResponse register(RegisterRequest r) {
    if (
      users.existsByEmailIgnoreCase(r.email())
    ) throw new BusinessExceptions.Conflict("Email is already registered");
    AppUser u = users.save(
      new AppUser(
        r.fullName(),
        r.email(),
        encoder.encode(r.password()),
        RoleName.CUSTOMER
      )
    );
    customers.save(new Customer(r.fullName(), r.email(), null, u));
    return token(u);
  }

  public TokenResponse login(AuthRequest r) {
    auth.authenticate(
      new UsernamePasswordAuthenticationToken(r.email(), r.password())
    );
    return token(users.findByEmailIgnoreCase(r.email()).orElseThrow());
  }

  private TokenResponse token(AppUser u) {
    return new TokenResponse(
      jwt.generate(u.getEmail(), u.getRole().name()),
      "Bearer",
      u.getEmail(),
      u.getRole().name()
    );
  }
}
