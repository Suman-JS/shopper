package com.sumanjs.shopper.modules.auth.config;

import com.sumanjs.shopper.common.response.ApiResponse;
import com.sumanjs.shopper.modules.auth.repositories.AuthRepository;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Bean
  public AccessDeniedHandler apiAccessDeniedHandler(ObjectMapper objectMapper) {
    return (request, response, exception) -> {
      response.setStatus(HttpStatus.FORBIDDEN.value());
      response.setContentType("application/json");
      objectMapper.writeValue(
          response.getOutputStream(),
          new ApiResponse.ErrorResponse(
              "You do not have permission to access this resource.", List.of()));
    };
  }

  @Bean
  public AuthenticationEntryPoint apiAuthenticationEntryPoint(ObjectMapper objectMapper) {
    return (request, response, exception) -> {
      response.setStatus(HttpStatus.UNAUTHORIZED.value());
      response.setContentType("application/json");
      objectMapper.writeValue(
          response.getOutputStream(),
          new ApiResponse.ErrorResponse("Authentication is required.", List.of()));
    };
  }

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
      throws Exception {
    return configuration.getAuthenticationManager();
  }

  @Bean
  public AuthenticationProvider authenticationProvider(
      UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
    provider.setPasswordEncoder(passwordEncoder);
    return provider;
  }

  @Bean
  public PublicEndpointAuthorizationManager publicEndpointAuthorizationManager(
      RequestMappingHandlerMapping handlerMapping) {
    return new PublicEndpointAuthorizationManager(handlerMapping);
  }

  @Bean
  public SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      AuthenticationProvider authenticationProvider,
      PublicEndpointAuthorizationManager publicAuthorization,
      JWTService jwtService,
      AuthRepository authRepository,
      AuthenticationEntryPoint apiAuthenticationEntryPoint,
      AccessDeniedHandler apiAccessDeniedHandler)
      throws Exception {

    return http.csrf(csrf -> csrf.disable())
        .authenticationProvider(authenticationProvider)
        .authorizeHttpRequests(request ->
            request
                .requestMatchers(
                    "/v3/api-docs",
                    "/v3/api-docs/**",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/swagger-resources/**",
                    "/webjars/**")
                .permitAll()
                .anyRequest()
                .access(publicAuthorization))
        .exceptionHandling(exceptions ->
            exceptions
                .authenticationEntryPoint(apiAuthenticationEntryPoint)
                .accessDeniedHandler(apiAccessDeniedHandler))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .addFilterBefore(
            new JwtAuthenticationFilter(jwtService, authRepository),
            UsernamePasswordAuthenticationFilter.class)
        .build();
  }
}
