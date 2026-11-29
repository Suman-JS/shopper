package com.sumanjs.shopper.modules.auth.config;

import com.sumanjs.shopper.common.response.InvalidTokenException;
import com.sumanjs.shopper.modules.auth.repositories.AuthRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private static final String BEARER_PREFIX = "Bearer ";

  private final JWTService jwtService;
  private final AuthRepository authRepository;

  public JwtAuthenticationFilter(JWTService jwtService, AuthRepository authRepository) {
    this.jwtService = jwtService;
    this.authRepository = authRepository;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    String header = request.getHeader(HttpHeaders.AUTHORIZATION);

    if (header != null
        && header.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())
        && SecurityContextHolder.getContext().getAuthentication() == null) {
      authenticate(header.substring(BEARER_PREFIX.length()).trim(), request);
    }

    filterChain.doFilter(request, response);
  }

  private void authenticate(String token, HttpServletRequest request) {
    try {
      Claims claims = jwtService.parseAccessToken(token);
      UUID userId = UUID.fromString(claims.getSubject());

      authRepository
          .findById(userId)
          .filter(user -> user.getDeletedAt() == null)
          .map(UserPrincipal::new)
          .filter(principal -> principal.isEnabled() && principal.isAccountNonLocked())
          .ifPresent(principal -> {
            UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                    principal, null, principal.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
          });
    } catch (InvalidTokenException | IllegalArgumentException ex) {
      SecurityContextHolder.clearContext();
    }
  }
}
