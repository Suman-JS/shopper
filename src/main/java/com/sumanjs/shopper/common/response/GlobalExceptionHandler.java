package com.sumanjs.shopper.common.response;

import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
    return ApiResponse.error(
        HttpStatus.FORBIDDEN, "You do not have permission to perform this action.");
  }

  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleAuthentication(
      AuthenticationException ex) {
    return ApiResponse.error(HttpStatus.UNAUTHORIZED, "Authentication failed.");
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleBadCredentials(
      BadCredentialsException ex) {
    return ApiResponse.error(HttpStatus.UNAUTHORIZED, "Invalid credentials.");
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class
  })
  public ResponseEntity<ApiResponse.ErrorResponse> handleBadRequest(Exception ex) {
    return ApiResponse.error(HttpStatus.BAD_REQUEST, "The request is invalid.");
  }

  @ExceptionHandler(ResourceConflictException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleConflict(ResourceConflictException ex) {
    return ApiResponse.error(HttpStatus.CONFLICT, ex.getMessage());
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleConstraintViolation(
      ConstraintViolationException ex) {
    List<ApiResponse.ApiError> errors =
        ex.getConstraintViolations().stream()
            .map(violation ->
                new ApiResponse.ApiError(
                    violation.getPropertyPath().toString(), violation.getMessage()))
            .toList();
    return ApiResponse.error(HttpStatusCode.valueOf(422), "Validation failed.", errors);
  }

  @ExceptionHandler(DisabledException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleDisabled(DisabledException ex) {
    return ApiResponse.error(HttpStatus.FORBIDDEN, "Account is disabled.");
  }

  @ExceptionHandler(EmailNotVerifiedException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleEmailNotVerified(
      EmailNotVerifiedException ex) {
    return ApiResponse.error(HttpStatus.FORBIDDEN, ex.getMessage());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleIntegrity(
      DataIntegrityViolationException ex) {
    return ApiResponse.error(
        HttpStatus.CONFLICT, "The requested resource conflicts with existing data.");
  }

  @ExceptionHandler(InvalidOtpException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleInvalidOtp(InvalidOtpException ex) {
    return ApiResponse.error(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @ExceptionHandler(InvalidTokenException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleInvalidToken(InvalidTokenException ex) {
    return ApiResponse.error(HttpStatus.UNAUTHORIZED, ex.getMessage());
  }

  @ExceptionHandler(LockedException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleLocked(LockedException ex) {
    return ApiResponse.error(
        HttpStatus.LOCKED, "Account is locked. Please try again later or contact support.");
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleUnexpected(Exception ex) {
    return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse.ErrorResponse> handleValidation(
      MethodArgumentNotValidException ex) {
    List<ApiResponse.ApiError> errors =
        ex.getBindingResult().getFieldErrors().stream()
            .map(error -> new ApiResponse.ApiError(error.getField(), error.getDefaultMessage()))
            .toList();
    return ApiResponse.error(HttpStatusCode.valueOf(422), "Validation failed.", errors);
  }
}
