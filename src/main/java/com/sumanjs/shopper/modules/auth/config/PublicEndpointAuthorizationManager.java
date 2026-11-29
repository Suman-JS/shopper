package com.sumanjs.shopper.modules.auth.config;

import com.sumanjs.shopper.common.decorators.Public;
import java.util.function.Supplier;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

public class PublicEndpointAuthorizationManager
    implements AuthorizationManager<RequestAuthorizationContext> {

  private final RequestMappingHandlerMapping handlerMapping;

  public PublicEndpointAuthorizationManager(RequestMappingHandlerMapping handlerMapping) {
    this.handlerMapping = handlerMapping;
  }

  @Override
  public AuthorizationResult authorize(
      Supplier<? extends Authentication> authentication,
      RequestAuthorizationContext context) {
    try {
      var handler = handlerMapping.getHandler(context.getRequest());
      if (handler != null && handler.getHandler() instanceof HandlerMethod method) {
        boolean isPublic =
            AnnotatedElementUtils.hasAnnotation(method.getMethod(), Public.class)
                || AnnotatedElementUtils.hasAnnotation(method.getBeanType(), Public.class);
        if (isPublic) {
          return new AuthorizationDecision(true);
        }
      }
    } catch (Exception ignored) {
      // If endpoint resolution fails, default to requiring authentication.
    }

    Authentication current = authentication.get();
    return new AuthorizationDecision(
        current != null
            && current.isAuthenticated()
            && !(current instanceof AnonymousAuthenticationToken));
  }
}
