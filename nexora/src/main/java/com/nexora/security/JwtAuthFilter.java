package com.nexora.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

  private final JwtService jwt;
  private final CustomUserDetailsService users;

  public JwtAuthFilter(JwtService j, CustomUserDetailsService u) {
    jwt = j;
    users = u;
  }

  protected void doFilterInternal(
    HttpServletRequest req,
    HttpServletResponse res,
    FilterChain chain
  ) throws ServletException, IOException {
    String h = req.getHeader("Authorization");
    if (h != null && h.startsWith("Bearer ")) {
      String token = h.substring(7);
      try {
        String email = jwt.extractEmail(token);
        UserDetails d = users.loadUserByUsername(email);
        if (d.isEnabled()) {
          var a = new UsernamePasswordAuthenticationToken(
            d,
            null,
            d.getAuthorities()
          );
          a.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
          SecurityContextHolder.getContext().setAuthentication(a);
        }
      } catch (
        io.jsonwebtoken.JwtException
        | IllegalArgumentException
        | org.springframework.security.core.userdetails.UsernameNotFoundException invalid
      ) {
        SecurityContextHolder.clearContext();
      }
    }
    chain.doFilter(req, res);
  }
}
