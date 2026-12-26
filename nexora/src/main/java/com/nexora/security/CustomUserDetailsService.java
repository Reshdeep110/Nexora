package com.nexora.security;

import com.nexora.repository.UserRepository;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository users;

  public CustomUserDetailsService(UserRepository users) {
    this.users = users;
  }

  public UserDetails loadUserByUsername(String email) {
    var u = users
      .findByEmailIgnoreCase(email)
      .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    return new org.springframework.security.core.userdetails.User(
      u.getEmail(),
      u.getPasswordHash(),
      u.isActive(),
      true,
      true,
      true,
      List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()))
    );
  }
}
