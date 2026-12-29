package com.jio.dms.pricing.platform.util;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {

  @Autowired
  private JwtService jwtService;

  @Override
  protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain) throws ServletException, IOException {
    String authorizationHeader = request.getHeader("Authorization");
    String jwtToken = "";
    if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
      jwtToken = authorizationHeader.substring(7);
    }
    if (request.getServletPath().contains("/pricing/api/v1/product/test")
        || request.getServletPath().contains("/ajio/pricing/api/v1")
        || request.getServletPath().contains("/event/webhook")
        || request.getServletPath().contains("/_healthz")
        || request.getServletPath().contains("/_readyz")
        || request.getServletPath().startsWith("/fp/")
        || request.getServletPath().startsWith("/company/")
    ) {
      try {
        filterChain.doFilter(request, response);
      } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
      }
    } else {
      if (jwtService.validateToken(jwtToken)) {
        String username = jwtService.extractDomainId(jwtToken);
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            username, username, null
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
      }

      filterChain.doFilter(request, response);
    }
  }
}
