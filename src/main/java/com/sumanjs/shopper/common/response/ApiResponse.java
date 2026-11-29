package com.sumanjs.shopper.common.response;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

public record ApiResponse<T>(String message, T data) {

  public record ApiError(String field, String message) {}

  public record ErrorResponse(String message, List<ApiError> errors) {}

  public static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
    return ResponseEntity.ok(new ApiResponse<>(message, data));
  }

  public static <T> ResponseEntity<ApiResponse<T>> created(String message, T data) {
    return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(message, data));
  }

  public static ResponseEntity<ErrorResponse> error(
      HttpStatusCode status, String message, List<ApiError> errors) {
    return ResponseEntity.status(status).body(new ErrorResponse(message, errors));
  }

  public static ResponseEntity<ErrorResponse> error(HttpStatusCode status, String message) {
    return error(status, message, List.of());
  }

  public static ResponseEntity<ErrorResponse> error(HttpStatus status, String message) {
    return error(status, message, List.of());
  }
}
