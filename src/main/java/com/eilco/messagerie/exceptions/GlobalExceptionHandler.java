package com.eilco.messagerie.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

      @ExceptionHandler(UserNotFoundException.class)
      public ResponseEntity<Map<String, String>> handleUserNotFoundException(UserNotFoundException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("error", ex.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
      }

      @ExceptionHandler(GroupNotFoundException.class)
      public ResponseEntity<Map<String, String>> handleGroupNotFoundException(GroupNotFoundException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("error", ex.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
      }

      @ExceptionHandler(UserNotMemberException.class)
      public ResponseEntity<Map<String, String>> handleUserNotMemberException(UserNotMemberException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("error", ex.getMessage());
            return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
      }

      @ExceptionHandler(BadCredentialsException.class)
      public ResponseEntity<Map<String, String>> handleBadCredentialsException(BadCredentialsException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "Invalid username or password");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
      }

      @ExceptionHandler(MethodArgumentNotValidException.class)
      public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
            Map<String, String> response = new HashMap<>();
            String message = ex.getBindingResult().getFieldErrors().stream()
                        .map(error -> error.getField() + ": " + error.getDefaultMessage())
                        .collect(Collectors.joining("; "));
            response.put("error", message.isEmpty() ? "Validation failed" : message);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
      }

      @ExceptionHandler(Exception.class)
      public ResponseEntity<Map<String, String>> handleGlobalException(Exception ex) {
            Map<String, String> response = new HashMap<>();
            response.put("error", ex.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
      }

      @ExceptionHandler(NotificationNotFoundException.class)
      public ResponseEntity<Map<String, String>> handleNotificationNotFoundException(NotificationNotFoundException ex) {
      Map<String, String> response = new HashMap<>();
      response.put("error", ex.getMessage());
      return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
      }

      @ExceptionHandler(InvalidNotificationRequestException.class)
      public ResponseEntity<Map<String, String>> handleInvalidNotificationRequestException(InvalidNotificationRequestException ex) {
      Map<String, String> response = new HashMap<>();
      response.put("error", ex.getMessage());
      return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
      }

}
