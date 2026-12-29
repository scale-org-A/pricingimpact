package com.jio.dms.pricing.platform.config.basicAuth;

import com.jio.dms.pricing.platform.repository.ClientRepository;
import com.jio.dms.pricing.platform.repository.model.Client;
import com.jio.dms.pricing.platform.util.CommonUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class AuthRequestFilter extends OncePerRequestFilter {

  @Autowired
  private ClientRepository clientRepository;
  @Autowired
  private HandlerExceptionResolver handlerExceptionResolver;

  @Override
  protected void doFilterInternal(
    HttpServletRequest request, HttpServletResponse response, FilterChain chain)
    throws ServletException, IOException {

    if (request.getServletPath().contains("/pricing/api/v1/rules")
      || request.getServletPath().contains("/pricing/api/v1/download")
      || request.getServletPath().contains("/ajio/pricing/api/v1")
      || request.getServletPath().contains("/event/webhook")
      || request.getServletPath().contains("/_healthz")
      || request.getServletPath().contains("/_readyz")
      || request.getServletPath().startsWith("/fp/")
      || request.getServletPath().startsWith("/company/")
      || request.getServletPath().contains("/pricing/api/v1/uploads/")
      || request.getServletPath().contains("/pricing/api/v1/rules/download")
      || request.getServletPath().contains("pricing/api/v1/product/test")
      || request.getServletPath().contains("pricing/api/v1/product/testCron")
      || request.getServletPath().contains("pricing/api/testCron/impact")
      || request.getServletPath().contains("/pricing/api/v1/tenant/config")
      || request.getServletPath().contains("/pricing/api/v1/client")
      || request.getServletPath().contains("/pricing/api/v1/import")
      || request.getServletPath().contains("/pricing/api/v1/tenant/config/file")
      || request.getServletPath().contains("pricing/api/v1/impact/status")
      || request.getServletPath().contains("/pricing/api/v1/impact/approve")
    ) {
      try {
        chain.doFilter(request, response);
      } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
      }
    } else {

      boolean isValidClient = true;
      if (CommonUtil.isNullOrBlank(request.getHeader("Authorization"))) {
        throw new BadCredentialsException("Authorization,  valid string, null");
      }

      Optional<Client> clientIdDetails =
        clientRepository.findByClientId(request.getHeader("client-id"));

      if (clientIdDetails.isEmpty()
        || CommonUtil.isNullOrBlank(clientIdDetails.get().getName())
        || CommonUtil.isNullOrBlank(clientIdDetails.get().getClientAccessKey())) {
        throw new BadCredentialsException("Invalid client details");
      }

      String authInfo =
        Base64.getEncoder()
          .encodeToString(
            (clientIdDetails.get().getName()
              + ":"
              + clientIdDetails.get().getClientAccessKey())
              .getBytes());
      String authString = "Bearer " + authInfo;

      if (!request.getHeader("Authorization").equalsIgnoreCase(authString)) {
        throw new BadCredentialsException("Invalid client details");
      }

      List<GrantedAuthority> authorities = new ArrayList();
      authorities.add(new SimpleGrantedAuthority("Client"));
      UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
        request.getHeaders("client-id"), null, authorities);
      authToken
        .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
      SecurityContextHolder.getContext().setAuthentication(authToken);
      try {
        chain.doFilter(request, response);
      } catch (Exception e) {
        handlerExceptionResolver.resolveException(request, response, null, e);
      }
    }
  }
}
